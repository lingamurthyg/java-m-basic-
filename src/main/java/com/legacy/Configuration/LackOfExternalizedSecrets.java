// =============================================================================
// RULE ID   : cr-java-0113
// RULE NAME : Lack of Externalized Secrets
// CATEGORY  : Configuration
// DESCRIPTION: Application embeds API keys, authentication tokens, service credentials,
//              or encryption keys directly in source code, property files, or local
//              configuration files instead of using cloud-native secret management
//              services. This creates security vulnerabilities and prevents proper
//              credential lifecycle management.
// =============================================================================
package com.legacy.Configuration;

import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class LackOfExternalizedSecrets {

    // VIOLATION cr-java-0113: API keys hard-coded in source
    private static final String STRIPE_API_KEY         = "sk_live_4xTr7yB9mNpQ2wXvZaLkHj8cDe1fGu3iRo6sYt0";
    private static final String SENDGRID_API_KEY       = "SG.xKpQ8rNzT2mLvJwBcHdYeA.fZu7oX3nI9sWqVaPlKtMgRyCbE5jDhFNOUiGS";
    private static final String AWS_ACCESS_KEY_ID      = "AKIAIOSFODNN7EXAMPLE";
    private static final String AWS_SECRET_ACCESS_KEY  = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY";
    private static final String TWILIO_AUTH_TOKEN      = "d41d8cd98f00b204e9800998ecf8427e";

    // VIOLATION cr-java-0113: AES encryption key embedded as literal
    private static final byte[] AES_KEY_BYTES = "MyS3cr3tEncryptKey32BytesLong!X1".getBytes();

    // VIOLATION cr-java-0113: JWT signing secret embedded in code
    private static final String JWT_SECRET = "legacyapp_jwt_signing_secret_2024_do_not_share";

    public String getPaymentApiKey() {
        // VIOLATION cr-java-0113: Returning hard-coded live API key
        return STRIPE_API_KEY;
    }

    // VIOLATION cr-java-0113: Building auth header with embedded credentials
    public String buildAuthorizationHeader() {
        String credentials = "service_account:H@rdC0dedP@ssw0rd!";
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes());
    }

    // VIOLATION cr-java-0113: AES key constructed from embedded byte literal
    public SecretKeySpec getEncryptionKey() {
        return new SecretKeySpec(AES_KEY_BYTES, "AES");
    }

    // VIOLATION cr-java-0113: Inline OAuth client secret in method body
    public String getOAuthClientSecret(String clientId) {
        if ("payment-service".equals(clientId)) return "payment_oauth_secret_xyz789";
        if ("reporting-service".equals(clientId)) return "report_oauth_secret_abc456";
        return "default_oauth_secret_123";
    }

    // VIOLATION cr-java-0113: Database password set directly in connection properties
    public java.util.Properties buildConnectionProperties() {
        java.util.Properties p = new java.util.Properties();
        p.setProperty("user",            "app_user");
        p.setProperty("password",        "Pr0ductionP@ss!2024");  // VIOLATION cr-java-0113
        p.setProperty("ssl",             "true");
        return p;
    }
}
