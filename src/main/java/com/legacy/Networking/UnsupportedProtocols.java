// =============================================================================
// RULE ID   : cr-java-0115
// RULE NAME : Unsupported Protocols
// CATEGORY  : Networking
// DESCRIPTION: Application depends on network protocols like FTP, SMB/CIFS, or
//              other legacy protocols that are typically not supported or available
//              in cloud networking environments. Cloud platforms prioritize HTTP/HTTPS,
//              and legacy protocol support may be limited or blocked by security policies.
// =============================================================================
package com.legacy.Networking;

import java.io.*;
import java.net.*;

public class UnsupportedProtocols {

    // VIOLATION cr-java-0115: FTP URL — FTP blocked in most cloud security groups
    private static final String FTP_SERVER = "ftp://files.corp.internal";

    // VIOLATION cr-java-0115: Connecting to FTP server using URL stream
    public byte[] downloadFromFtp(String remotePath) throws IOException {
        URL ftpUrl = new URL(FTP_SERVER + "/" + remotePath);
        // VIOLATION cr-java-0115: FTP protocol — not allowed through cloud NAT/security groups
        try (InputStream is = ftpUrl.openStream()) {
            return is.readAllBytes();
        }
    }

    // VIOLATION cr-java-0115: Apache Commons Net FtpClient (legacy FTP transfer)
    public void uploadToFtpServer(String host, String remotePath,
                                   byte[] data) throws IOException {
        // VIOLATION cr-java-0115: FTP upload — active/passive FTP fails behind cloud LB/NAT
        Socket controlSocket = new Socket(host, 21); // FTP control port
        PrintWriter out = new PrintWriter(controlSocket.getOutputStream(), true);
        out.println("USER ftpuser");
        out.println("PASS ftppassword");
        out.println("STOR " + remotePath);
        controlSocket.close();
        System.out.println("FTP upload attempted (blocked in cloud).");
    }

    // VIOLATION cr-java-0115: SMB/CIFS UNC-style path access via file URI
    public void readFromNetworkShare(String uncPath) throws IOException {
        // VIOLATION cr-java-0115: UNC path \\server\share — SMB not available in cloud VPCs
        File smbFile = new File("\\\\fileserver.corp.internal\\shared\\" + uncPath);
        if (!smbFile.exists()) {
            throw new IOException("SMB share not accessible: " + smbFile.getPath());
        }
        byte[] data = java.nio.file.Files.readAllBytes(smbFile.toPath());
        System.out.println("Read " + data.length + " bytes from SMB share.");
    }

    // VIOLATION cr-java-0115: Telnet-style raw TCP to legacy system
    public String telnetConnect(String host, int port) throws IOException {
        // VIOLATION cr-java-0115: Telnet protocol (unencrypted) — blocked by cloud security policies
        Socket telnetSocket = new Socket(host, 23); // Telnet default port
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(telnetSocket.getInputStream()));
        String banner = reader.readLine();
        telnetSocket.close();
        return banner;
    }

    // VIOLATION cr-java-0115: FTP URL in configuration used for report delivery
    public void deliverReportViaFtp(String reportPath) throws IOException {
        // VIOLATION cr-java-0115: ftp:// URL scheme — not traversable in cloud environments
        URL destination = new URL("ftp://reports.corp.internal/incoming/" +
                new File(reportPath).getName());
        URLConnection conn = destination.openConnection();
        conn.setDoOutput(true);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(java.nio.file.Files.readAllBytes(
                    java.nio.file.Paths.get(reportPath)));
        }
        System.out.println("Report delivered via FTP: " + destination);
    }
}
