// =============================================================================
// RULE ID   : cr-java-0062
// RULE NAME : Local File System Write Operations
// CATEGORY  : FileSystem
// DESCRIPTION: Application performs direct write operations to local file system
//              locations for data persistence or temporary storage. In cloud and
//              containerized environments, local file systems are ephemeral and
//              data written locally will be lost when containers restart or scale.
// =============================================================================
package com.legacy.FileSystem;

import java.io.*;
import java.nio.file.*;

public class LocalFileSystemWrite {

    // VIOLATION cr-java-0062: FileWriter writing persistent data to local disk
    public void persistOrderData(String orderId, String orderJson) throws IOException {
        String filePath = "/var/data/orders/" + orderId + ".json";
        // VIOLATION cr-java-0062: Writing business data to local file system
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(orderJson);
        }
        System.out.println("Order persisted locally: " + filePath);
    }

    // VIOLATION cr-java-0062: FileOutputStream writing session state to local disk
    public void persistSessionState(String sessionId, byte[] state) throws IOException {
        // VIOLATION cr-java-0062: Session state written to ephemeral local storage
        String sessionFile = "/tmp/sessions/" + sessionId + ".bin";
        try (FileOutputStream fos = new FileOutputStream(sessionFile)) {
            fos.write(state);
        }
    }

    // VIOLATION cr-java-0062: BufferedWriter appending audit log to local file
    public void writeAuditLog(String entry) throws IOException {
        // VIOLATION cr-java-0062: Audit log written only to local file — lost on container restart
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter("/var/log/legacyapp/audit.log", true))) {
            bw.write(entry);
            bw.newLine();
        }
    }

    // VIOLATION cr-java-0062: Files.write for report storage on local disk
    public void storeReport(String reportId, byte[] pdfBytes) throws IOException {
        Path reportPath = Paths.get("/opt/legacyapp/reports", reportId + ".pdf");
        // VIOLATION cr-java-0062: Report stored only locally — unavailable to other pods
        Files.write(reportPath, pdfBytes);
    }

    // VIOLATION cr-java-0062: ObjectOutputStream serialising objects to local disk
    public void cacheComputedResult(String key, Object result) throws IOException {
        String cacheFile = "/tmp/cache/" + key + ".ser";
        // VIOLATION cr-java-0062: Serialised cache on local disk — not shared across instances
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(cacheFile))) {
            oos.writeObject(result);
        }
    }
}
