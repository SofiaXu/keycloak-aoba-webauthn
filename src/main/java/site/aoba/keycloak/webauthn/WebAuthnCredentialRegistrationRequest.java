package site.aoba.keycloak.webauthn;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.keycloak.models.credential.WebAuthnCredentialModel;
import org.keycloak.services.validation.Validation;

/**
 * Payload used by administrators to provision WebAuthn credentials on behalf of
 * users.
 */
public class WebAuthnCredentialRegistrationRequest {

    private String userId;
    private String credentialType;
    private String credentialLabel;
    private String aaguid;
    private String credentialId;
    private String attestationStatement;
    private String credentialPublicKey;
    private Long counter;
    private String attestationStatementFormat;
    private Set<String> transports;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCredentialType() {
        return credentialType;
    }

    public void setCredentialType(String credentialType) {
        this.credentialType = credentialType;
    }

    public String getCredentialLabel() {
        return credentialLabel;
    }

    public void setCredentialLabel(String credentialLabel) {
        this.credentialLabel = credentialLabel;
    }

    public String getAaguid() {
        return aaguid;
    }

    public void setAaguid(String aaguid) {
        this.aaguid = aaguid;
    }

    public String getCredentialId() {
        return credentialId;
    }

    public void setCredentialId(String credentialId) {
        this.credentialId = credentialId;
    }

    public String getAttestationStatement() {
        return attestationStatement;
    }

    public void setAttestationStatement(String attestationStatement) {
        this.attestationStatement = attestationStatement;
    }

    public String getCredentialPublicKey() {
        return credentialPublicKey;
    }

    public void setCredentialPublicKey(String credentialPublicKey) {
        this.credentialPublicKey = credentialPublicKey;
    }

    public Long getCounter() {
        return counter;
    }

    public void setCounter(Long counter) {
        this.counter = counter;
    }

    public String getAttestationStatementFormat() {
        return attestationStatementFormat;
    }

    public void setAttestationStatementFormat(String attestationStatementFormat) {
        this.attestationStatementFormat = attestationStatementFormat;
    }

    public Set<String> getTransports() {
        return transports;
    }

    public void setTransports(Set<String> transports) {
        this.transports = transports == null ? null : new LinkedHashSet<>(transports);
    }

    public List<String> validateRequiredFields() {
        List<String> missing = new ArrayList<>();
        if (Validation.isBlank(userId)) {
            missing.add("userId");
        }
        if (Validation.isBlank(aaguid)) {
            missing.add("aaguid");
        }
        if (Validation.isBlank(credentialId)) {
            missing.add("credentialId");
        }
        if (Validation.isBlank(attestationStatement)) {
            missing.add("attestationStatement");
        }
        if (Validation.isBlank(credentialPublicKey)) {
            missing.add("credentialPublicKey");
        }
        if (counter == null) {
            missing.add("counter");
        }
        if (Validation.isBlank(attestationStatementFormat)) {
            missing.add("attestationStatementFormat");
        }
        return missing;
    }

    public String credentialTypeOrDefault() {
        return Validation.isBlank(credentialType) ? WebAuthnCredentialModel.TYPE_TWOFACTOR : credentialType;
    }

    public String credentialLabelOrDefault() {
        if (!Validation.isBlank(credentialLabel)) {
            return credentialLabel;
        }
        if (!Validation.isBlank(credentialId)) {
            return credentialId;
        }
        return "WebAuthn Security Key";
    }

    public long counterOrDefault() {
        return counter == null ? 0L : counter.longValue();
    }

    public Set<String> transportsOrEmpty() {
        return transports == null ? Collections.emptySet() : transports;
    }
}
