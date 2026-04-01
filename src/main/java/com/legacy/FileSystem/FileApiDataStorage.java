// =============================================================================
// RULE ID   : cr-java-0063
// RULE NAME : Java.io.File Usage for Data Storage
// CATEGORY  : FileSystem
// DESCRIPTION: Application uses Java File API (java.io.File) for persistent data
//              storage operations instead of utilizing cloud-native storage services.
//              This pattern assumes local file system availability and persistence,
//              which violates cloud storage patterns where data should be externalized.
// =============================================================================
package com.legacy.FileSystem;

import java.io.*;
import java.util.*;

public class FileApiDataStorage {

    // VIOLATION cr-java-0063: java.io.File used as a persistent data store
    private static final File DATA_STORE_DIR = new File("/var/data/legacyapp/store");

    public void saveRecord(String recordId, String jsonData) throws IOException {
        // VIOLATION cr-java-0063: Creating File object and writing — local disk as DB
        File record = new File(DATA_STORE_DIR, recordId + ".json");
        try (PrintWriter pw = new PrintWriter(new FileWriter(record))) {
            pw.print(jsonData);
        }
    }

    public String loadRecord(String recordId) throws IOException {
        // VIOLATION cr-java-0063: Reading data from local File — assumes file persists
        File record = new File(DATA_STORE_DIR, recordId + ".json");
        if (!record.exists()) return null;

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(record))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    public boolean deleteRecord(String recordId) {
        // VIOLATION cr-java-0063: File.delete used as record removal — local FS only
        File record = new File(DATA_STORE_DIR, recordId + ".json");
        return record.delete();
    }

    public List<String> listAllRecords() {
        // VIOLATION cr-java-0063: File.list() enumerating local data store directory
        String[] fileNames = DATA_STORE_DIR.list(
                (dir, name) -> name.endsWith(".json"));
        if (fileNames == null) return Collections.emptyList();
        return Arrays.asList(fileNames);
    }

    public void archiveRecord(String recordId) throws IOException {
        // VIOLATION cr-java-0063: File.renameTo for archival — local FS rename operation
        File src  = new File(DATA_STORE_DIR, recordId + ".json");
        File dest = new File("/var/data/legacyapp/archive", recordId + ".json.bak");
        if (!src.renameTo(dest)) {
            throw new IOException("Archive failed for record: " + recordId);
        }
    }

    public long getStorageUsedBytes() {
        // VIOLATION cr-java-0063: File.length() summing local storage — meaningless in cloud
        long total = 0;
        File[] files = DATA_STORE_DIR.listFiles();
        if (files != null) {
            for (File f : files) total += f.length();
        }
        return total;
    }
}
