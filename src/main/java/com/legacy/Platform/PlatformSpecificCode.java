// =============================================================================
// RULE ID   : cr-java-0109
// RULE NAME : Platform-Specific Code
// CATEGORY  : Platform
// DESCRIPTION: Application contains operating system-specific code, file system
//              path handling, or system calls that assume particular OS environments
//              (Windows vs Linux). This prevents portability across different cloud
//              platforms and container base images.
// =============================================================================
package com.legacy.Platform;

import java.io.*;
import java.nio.file.*;

public class PlatformSpecificCode {

    // VIOLATION cr-java-0109: Hard-coded Windows path separator in file logic
    public String buildWindowsPath(String base, String fileName) {
        // VIOLATION cr-java-0109: Backslash path separator — fails on Linux containers
        return base + "\\" + fileName;
    }

    // VIOLATION cr-java-0109: OS detection used to branch business logic
    public String getConfigDirectory() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            // VIOLATION cr-java-0109: Windows-only path — not present in Linux containers
            return "C:\\ProgramData\\LegacyApp\\Config";
        } else if (os.contains("linux")) {
            return "/etc/legacyapp";
        } else {
            throw new UnsupportedOperationException("Unsupported OS: " + os);
        }
    }

    // VIOLATION cr-java-0109: Runtime.exec with OS-specific shell command
    public String executeShellCommand(String command) throws IOException {
        String os = System.getProperty("os.name").toLowerCase();
        String[] shellCmd;
        if (os.contains("windows")) {
            // VIOLATION cr-java-0109: cmd.exe — Windows-only, not in Linux containers
            shellCmd = new String[]{"cmd.exe", "/c", command};
        } else {
            // VIOLATION cr-java-0109: /bin/sh — assumes bash/sh availability in container
            shellCmd = new String[]{"/bin/sh", "-c", command};
        }
        Process p = Runtime.getRuntime().exec(shellCmd);
        return new String(p.getInputStream().readAllBytes());
    }

    // VIOLATION cr-java-0109: ProcessBuilder calling OS-specific system utility
    public void clearDnsCache() throws Exception {
        String os = System.getProperty("os.name").toLowerCase();
        ProcessBuilder pb;
        if (os.contains("windows")) {
            // VIOLATION cr-java-0109: ipconfig — Windows-only command
            pb = new ProcessBuilder("ipconfig", "/flushdns");
        } else {
            // VIOLATION cr-java-0109: nscd — not present in all Linux container images
            pb = new ProcessBuilder("nscd", "-i", "hosts");
        }
        pb.start().waitFor();
    }

    // VIOLATION cr-java-0109: File permission setting using POSIX-specific API
    public void secureConfigFile(String path) throws IOException {
        File configFile = new File(path);
        // VIOLATION cr-java-0109: POSIX permission check — not supported on Windows
        try {
            Set<PosixFilePermission> perms = java.nio.file.attribute.PosixFilePermissions
                    .fromString("rw-------");
            Files.setPosixFilePermissions(configFile.toPath(), perms);
        } catch (UnsupportedOperationException e) {
            // VIOLATION cr-java-0109: Silent fallback means security setting never applied in some envs
            System.out.println("POSIX permissions not supported on this platform.");
        }
    }

    // VIOLATION cr-java-0109: Windows-specific environment variable lookup
    public String getWindowsUsername() {
        // VIOLATION cr-java-0109: USERNAME is a Windows env var — returns null on Linux
        String user = System.getenv("USERNAME");
        if (user == null) {
            // VIOLATION cr-java-0109: Fallback still assumes a user-based OS concept
            user = System.getenv("USER"); // Linux fallback — inconsistent between environments
        }
        return user;
    }

    // VIOLATION cr-java-0109: Hard-coded Linux /proc filesystem access
    public String readProcessMemoryInfo() throws IOException {
        // VIOLATION cr-java-0109: /proc/meminfo — Linux-only virtual filesystem
        return Files.readString(Paths.get("/proc/meminfo"));
    }

    // Required import for POSIX
    private static final java.util.Set<java.nio.file.attribute.PosixFilePermission> EMPTY_SET =
            new java.util.HashSet<>();
}
