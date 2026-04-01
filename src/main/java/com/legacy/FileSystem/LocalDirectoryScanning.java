// =============================================================================
// RULE ID   : cr-java-0064
// RULE NAME : Local Directory Scanning
// CATEGORY  : FileSystem
// DESCRIPTION: Application scans or enumerates local directories to discover files
//              or resources, assuming a persistent and predictable file system
//              structure. This pattern fails in containerized environments where
//              file systems are minimal and ephemeral.
// =============================================================================
package com.legacy.FileSystem;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

public class LocalDirectoryScanning {

    // VIOLATION cr-java-0064: File.listFiles() scanning local upload directory
    public List<File> scanUploadedFiles(String uploadDir) {
        File dir = new File(uploadDir);
        // VIOLATION cr-java-0064: listFiles assumes persistent local directory structure
        File[] files = dir.listFiles(f -> f.isFile() && f.getName().endsWith(".csv"));
        return files != null ? Arrays.asList(files) : Collections.emptyList();
    }

    // VIOLATION cr-java-0064: Files.walk scanning local directory tree
    public void processAllReports() throws IOException {
        Path reportsRoot = Paths.get("/opt/legacyapp/reports");
        // VIOLATION cr-java-0064: Files.walk assumes persistent local directory hierarchy
        Files.walk(reportsRoot)
                .filter(p -> p.toString().endsWith(".pdf"))
                .forEach(p -> System.out.println("Found report: " + p));
    }

    // VIOLATION cr-java-0064: DirectoryStream iterating local incoming folder
    public List<String> pollIncomingMessages() throws IOException {
        List<String> messages = new ArrayList<>();
        Path incomingDir = Paths.get("/var/data/legacyapp/incoming");
        // VIOLATION cr-java-0064: DirectoryStream over local ephemeral directory
        try (DirectoryStream<Path> stream =
                     Files.newDirectoryStream(incomingDir, "*.xml")) {
            for (Path entry : stream) {
                messages.add(new String(Files.readAllBytes(entry)));
                Files.delete(entry); // consume and delete
            }
        }
        return messages;
    }

    // VIOLATION cr-java-0064: FileVisitor walking local plugin directory for discovery
    public List<String> discoverPlugins() throws IOException {
        List<String> plugins = new ArrayList<>();
        Path pluginDir = Paths.get("/opt/legacyapp/plugins");

        // VIOLATION cr-java-0064: walkFileTree assumes JAR files exist on local disk
        Files.walkFileTree(pluginDir, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (file.toString().endsWith(".jar")) {
                    plugins.add(file.toString());
                }
                return FileVisitResult.CONTINUE;
            }
        });
        return plugins;
    }
}
