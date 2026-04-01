// =============================================================================
// RULE ID   : cr-java-0092
// RULE NAME : Hard-coded Certificates
// CATEGORY  : Security
// DESCRIPTION: Application contains SSL/TLS certificates, private keys, or
//              certificate authorities directly embedded in source code or packaged
//              within the application. This creates severe security vulnerabilities,
//              prevents certificate rotation, and makes environment-specific
//              certificate management impossible.
// =============================================================================
package com.legacy.Security;

import javax.net.ssl.*;
import java.io.*;
import java.security.*;
import java.security.cert.*;
import java.util.Base64;

public class HardCodedCertificates {

    // VIOLATION cr-java-0092: PEM-encoded certificate embedded as string literal
    private static final String HARD_CODED_CERT =
            "-----BEGIN CERTIFICATE-----\n" +
            "MIICpDCCAYwCCQDU+pQ4pHgSpDANBgkqhkiG9w0BAQsFADAUMRIwEAYDVQQDDAls\n" +
            "b2NhbGhvc3QwHhcNMjQwMTAxMDAwMDAwWhcNMjUwMTAxMDAwMDAwWjAUMRIwEAYD\n" +
            "VQQDDAlsb2NhbGhvc3QwggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQC7\n" +
            "-----END CERTIFICATE-----";

    // VIOLATION cr-java-0092: Private key embedded as string — severe security risk
    private static final String HARD_CODED_PRIVATE_KEY =
            "-----BEGIN PRIVATE KEY-----\n" +
            "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQC7o4qne60TB3wo\n" +
            "examplePrivateKeyDataHardCodedInSourceNotRealButFlaggable==\n" +
            "-----END PRIVATE KEY-----";

    // VIOLATION cr-java-0092: Hard-coded KeyStore path and password
    private static final String KEYSTORE_PATH     = "/opt/legacyapp/security/app.jks";
    private static final String KEYSTORE_PASSWORD = "changeit123!";

    // VIOLATION cr-java-0092: TrustStore loaded from classpath (bundled in JAR)
    public SSLContext buildSslContextFromClasspath() throws Exception {
        // VIOLATION cr-java-0092: KeyStore loaded from classpath-bundled file
        KeyStore ks = KeyStore.getInstance("JKS");
        try (InputStream is = getClass().getResourceAsStream("/certs/keystore.jks")) {
            // VIOLATION cr-java-0092: Hard-coded keystore password
            ks.load(is, "keystorepass".toCharArray());
        }

        KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
        kmf.init(ks, "keystorepass".toCharArray()); // VIOLATION cr-java-0092: password literal

        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(kmf.getKeyManagers(), null, null);
        return ctx;
    }

    // VIOLATION cr-java-0092: Certificate parsed from hard-coded PEM string
    public X509Certificate loadEmbeddedCertificate() throws Exception {
        byte[] certBytes = Base64.getDecoder().decode(
                HARD_CODED_CERT.replaceAll("-----.*-----", "").replaceAll("\\s", ""));
        // VIOLATION cr-java-0092: Certificate created from embedded literal — cannot rotate
        return (X509Certificate) CertificateFactory.getInstance("X.509")
                .generateCertificate(new ByteArrayInputStream(certBytes));
    }

    // VIOLATION cr-java-0092: SSLContext trusting all certificates — disables verification
    public SSLContext createTrustAllContext() throws Exception {
        // VIOLATION cr-java-0092: TrustManager that accepts all certs — security bypass
        TrustManager[] trustAll = new TrustManager[] {
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                public void checkClientTrusted(X509Certificate[] c, String t) {}
                public void checkServerTrusted(X509Certificate[] c, String t) {}
            }
        };
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(null, trustAll, new SecureRandom());
        return ctx;
    }

    // VIOLATION cr-java-0092: KeyStore opened from local file with embedded password
    public KeyStore loadLocalKeyStore() throws Exception {
        KeyStore ks = KeyStore.getInstance("PKCS12");
        // VIOLATION cr-java-0092: Local JKS path and password both hard-coded
        try (FileInputStream fis = new FileInputStream(KEYSTORE_PATH)) {
            ks.load(fis, KEYSTORE_PASSWORD.toCharArray());
        }
        return ks;
    }
}
