// =============================================================================
// RULE ID   : cr-java-0090
// RULE NAME : File-based Authentication
// CATEGORY  : Security
// DESCRIPTION: Application stores authentication credentials, user data, or
//              security tokens in local files rather than using cloud-native
//              identity and access management services. This approach doesn't scale
//              horizontally and creates security and consistency issues in
//              distributed cloud environments.
// =============================================================================
package com.legacy.Security;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

public class FileBasedAuthentication {

    // VIOLATION cr-java-0090: User credentials stored in local file
    private static final String USER_FILE    = "/opt/legacyapp/security/users.properties";
    // VIOLATION cr-java-0090: Session tokens persisted to local file system
    private static final String SESSION_FILE = "/opt/legacyapp/security/sessions.dat";
    // VIOLATION cr-java-0090: Access control list stored in local text file
    private static final String ACL_FILE     = "/opt/legacyapp/security/acl.txt";

    // VIOLATION cr-java-0090: Loading user passwords from local properties file
    public boolean authenticate(String username, String password) throws Exception {
        Properties users = new Properties();
        // VIOLATION cr-java-0090: File-based user store — not shared across pods
        try (InputStream is = new FileInputStream(USER_FILE)) {
            users.load(is);
        }
        String storedHash = users.getProperty(username);
        if (storedHash == null) return false;

        MessageDigest md = MessageDigest.getInstance("MD5");
        // VIOLATION cr-java-0090: MD5 hash comparison — insecure and file-local
        String inputHash = Base64.getEncoder().encodeToString(
                md.digest(password.getBytes()));
        return storedHash.equals(inputHash);
    }

    // VIOLATION cr-java-0090: Writing session token to local file — not visible to other pods
    public void persistSession(String sessionId, String username) throws IOException {
        // VIOLATION cr-java-0090: Session tokens written to local disk — breaks horizontal scaling
        try (PrintWriter pw = new PrintWriter(
                new FileWriter(SESSION_FILE, true))) {
            pw.println(sessionId + "=" + username + "=" +
                    System.currentTimeMillis());
        }
    }

    // VIOLATION cr-java-0090: Reading ACL from local text file
    public boolean hasPermission(String username, String resource) throws IOException {
        // VIOLATION cr-java-0090: Local ACL file — updates require touching every pod's disk
        List<String> aclLines = Files.readAllLines(Paths.get(ACL_FILE));
        return aclLines.stream()
                .anyMatch(line -> line.startsWith(username + ":" + resource));
    }

    // VIOLATION cr-java-0090: Adding user directly to local file — not propagated to other pods
    public void addUser(String username, String passwordHash) throws IOException {
        Properties users = new Properties();
        try (InputStream is = new FileInputStream(USER_FILE)) {
            users.load(is);
        }
        users.setProperty(username, passwordHash);
        // VIOLATION cr-java-0090: Saving updated user store to local file only
        try (OutputStream os = new FileOutputStream(USER_FILE)) {
            users.store(os, "User credentials store - last updated: " + new Date());
        }
    }
}
