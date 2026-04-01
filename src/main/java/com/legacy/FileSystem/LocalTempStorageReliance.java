// =============================================================================
// RULE ID   : cr-java-0112
// RULE NAME : Local Temporary Storage Reliance
// CATEGORY  : FileSystem
// DESCRIPTION: Application writes temporary files, cache data, or intermediate
//              processing results to local temporary directories and assumes this
//              data will persist across application restarts. In cloud containers,
//              temporary storage is ephemeral and data is lost during lifecycle events.
// =============================================================================
package com.legacy.FileSystem;

import java.io.*;
import java.nio.file.*;

public class LocalTempStorageReliance {

    // VIOLATION cr-java-0112: Hard-coded /tmp path for intermediate processing
    private static final String TEMP_PROCESSING_DIR = "/tmp/legacyapp/processing";

    // VIOLATION cr-java-0112: Writing intermediate batch results to /tmp
    public void writeBatchChunk(int chunkId, byte[] data) throws IOException {
        String chunkPath = TEMP_PROCESSING_DIR + "/chunk_" + chunkId + ".bin";
        // VIOLATION cr-java-0112: /tmp data assumed to survive across container restarts
        try (FileOutputStream fos = new FileOutputStream(chunkPath)) {
            fos.write(data);
        }
        System.out.println("Chunk written to temp: " + chunkPath);
    }

    // VIOLATION cr-java-0112: File.createTempFile with assumption of persistence
    public File createWorkingCopy(String originalPath) throws IOException {
        // VIOLATION cr-java-0112: Temp file expected to be readable by other processes/later
        File tempFile = File.createTempFile("legacyapp_work_", ".tmp",
                new File("/tmp/legacyapp"));
        Files.copy(Paths.get(originalPath), tempFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Working copy at: " + tempFile.getAbsolutePath());
        return tempFile; // returned path shared with other components
    }

    // VIOLATION cr-java-0112: Resumable upload state stored in /tmp across requests
    public void saveUploadProgress(String uploadId, long bytesReceived) throws IOException {
        String progressFile = "/tmp/uploads/" + uploadId + ".progress";
        // VIOLATION cr-java-0112: Progress state in local /tmp — lost if pod restarts mid-upload
        try (PrintWriter pw = new PrintWriter(progressFile)) {
            pw.println(bytesReceived);
        }
    }

    public long getUploadProgress(String uploadId) throws IOException {
        String progressFile = "/tmp/uploads/" + uploadId + ".progress";
        // VIOLATION cr-java-0112: Reading progress from local /tmp — fails on different pod
        File f = new File(progressFile);
        if (!f.exists()) return 0L;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            return Long.parseLong(br.readLine().trim());
        }
    }

    // VIOLATION cr-java-0112: Caching rendered templates in /tmp for reuse
    public String getCachedTemplate(String templateName) throws IOException {
        File cached = new File("/tmp/legacyapp/templates/" + templateName + ".html");
        // VIOLATION cr-java-0112: Template cache in local /tmp — other pods see cold cache
        if (!cached.exists()) return null;
        return new String(Files.readAllBytes(cached.toPath()));
    }
}
