package site.aoba.keycloak.webauthn;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.keycloak.events.admin.OperationType;
import org.keycloak.credential.CredentialModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.credential.WebAuthnCredentialModel;
import org.keycloak.services.ErrorResponse;
import org.keycloak.services.resources.admin.AdminEventBuilder;
import org.keycloak.services.resources.admin.permissions.AdminPermissionEvaluator;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class WebAuthnAdminResource {

    private final KeycloakSession session;
    private final RealmModel realm;
    private final AdminPermissionEvaluator permissions;
    private final AdminEventBuilder adminEvent;

    public WebAuthnAdminResource(KeycloakSession session, RealmModel realm, AdminPermissionEvaluator permissions,
            AdminEventBuilder adminEvent) {
        this.session = session;
        this.realm = realm;
        this.permissions = permissions;
        this.adminEvent = adminEvent;
    }

    @POST
    @Path("credentials")
    public Response createCredential(WebAuthnCredentialRegistrationRequest request) {
        if (request == null) {
            throw ErrorResponse.error("Request body is empty", Response.Status.BAD_REQUEST);
        }

        List<String> missingFields = request.validateRequiredFields();
        if (!missingFields.isEmpty()) {
            throw ErrorResponse.error("Missing required fields: " + String.join(", ", missingFields),
                    Response.Status.BAD_REQUEST);
        }

        UserModel user = session.users().getUserById(realm, request.getUserId());
        if (user == null) {
            throw ErrorResponse.error("User not found", Response.Status.NOT_FOUND);
        }

        permissions.users().requireManage(user);

        ensureCredentialNotRegistered(user, request.getCredentialId());

        String credentialType = request.credentialTypeOrDefault();
        Set<String> transports = request.transportsOrEmpty();
        WebAuthnCredentialModel newCredential = WebAuthnCredentialModel.create(credentialType,
                request.credentialLabelOrDefault(), request.getAaguid(), request.getCredentialId(),
                request.getAttestationStatement(), request.getCredentialPublicKey(), request.counterOrDefault(),
                request.getAttestationStatementFormat(), transports);

        CredentialModel persisted = user.credentialManager().createStoredCredential(newCredential);

        adminEvent.operation(OperationType.CREATE)
                .resourcePath(session.getContext().getUri())
                .representation(request)
                .success();

        WebAuthnCredentialRegistrationResponse response = new WebAuthnCredentialRegistrationResponse(user.getId(),
                persisted.getId(), credentialType, newCredential.getWebAuthnCredentialData().getCredentialId(),
                newCredential.getUserLabel());

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    private void ensureCredentialNotRegistered(UserModel user, String credentialId) {
        if (credentialId == null) {
            return;
        }

        boolean alreadyExists = Stream
                .of(WebAuthnCredentialModel.TYPE_TWOFACTOR, WebAuthnCredentialModel.TYPE_PASSWORDLESS)
                .flatMap(type -> user.credentialManager().getStoredCredentialsByTypeStream(type))
                .map(WebAuthnCredentialModel::createFromCredentialModel)
                .map(WebAuthnCredentialModel::getWebAuthnCredentialData)
                .map(data -> data.getCredentialId())
                .anyMatch(existing -> credentialId.equals(existing));

        if (alreadyExists) {
            throw ErrorResponse.exists("WebAuthn credential already registered for this user");
        }
    }
}
