// =============================================================================
// RULE ID   : cr-java-0061
// RULE NAME : Hard-coded File Paths
// CATEGORY  : FileSystem
// DESCRIPTION: Application contains absolute file paths that reference specific
//              locations on the host file system. This creates dependencies on
//              fixed directory structures that do not exist in cloud environments
//              or containers where file systems are ephemeral and paths may differ.
// =============================================================================
package com.legacy.FileSystem;

import java.io.*;
import java.nio.file.*;

public class HardCodedFilePaths {

    // VIOLATION cr-java-0061: Absolute Linux/Unix path hard-coded as constant
    private static final String REPORT_OUTPUT_DIR = "/opt/legacyapp/reports/output";

    // VIOLATION cr-java-0061: Hard-coded Windows-style absolute path
    private static final String CONFIG_DIR = "C:\\AppConfig\\Settings";

    // VIOLATION cr-java-0061: Hard-coded data directory assuming persistent mount
    private final String dataDir = "/var/data/legacyapp";

    public void saveReport(String reportName, byte[] content) throws IOException {
        // VIOLATION cr-java-0061: Path.get with hard-coded absolute base
        Path reportPath = Paths.get("/opt/legacyapp/reports/output", reportName + ".pdf");

        if (!Files.exists(reportPath.getParent())) {
            Files.createDirectories(reportPath.getParent());
        }
        Files.write(reportPath, content);
        System.out.println("Report saved to: " + reportPath);
    }

    public void archiveOldReports() throws IOException {
        // VIOLATION cr-java-0061: Both source and destination are hard-coded absolute paths
        String source = "/opt/legacyapp/reports/output";
        String archive = "/mnt/archives/reports/2024";

        File srcDir = new File(source);
        File archDir = new File(archive);

        for (File f : srcDir.listFiles()) {
            Files.move(f.toPath(), new File(archDir, f.getName()).toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public String getConfigFilePath(String configName) {
        // VIOLATION cr-java-0061: Absolute path concatenation for config lookup
        return "/etc/legacyapp/config/" + configName + ".properties";
    }

    public void loadApplicationProperties() throws IOException {
        // VIOLATION cr-java-0061: Hard-coded absolute path to properties file
        File propsFile = new File("/opt/legacyapp/conf/application.properties");
        try (InputStream is = new FileInputStream(propsFile)) {
            java.util.Properties props = new java.util.Properties();
            props.load(is);
        }
    }
}
