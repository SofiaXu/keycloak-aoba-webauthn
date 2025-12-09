package site.aoba.keycloak.webauthn;

/**
 * Response returned once a credential has been created inside Keycloak.
 */
public class WebAuthnCredentialRegistrationResponse {

    private final String userId;
    private final String credentialRecordId;
    private final String credentialType;
    private final String credentialId;
    private final String credentialLabel;

    public WebAuthnCredentialRegistrationResponse(String userId, String credentialRecordId, String credentialType,
            String credentialId, String credentialLabel) {
        this.userId = userId;
        this.credentialRecordId = credentialRecordId;
        this.credentialType = credentialType;
        this.credentialId = credentialId;
        this.credentialLabel = credentialLabel;
    }

    public String getUserId() {
        return userId;
    }

    public String getCredentialRecordId() {
        return credentialRecordId;
    }

    public String getCredentialType() {
        return credentialType;
    }

    public String getCredentialId() {
        return credentialId;
    }

    public String getCredentialLabel() {
        return credentialLabel;
    }
}
