// =============================================================================
// RULE ID   : cr-java-0108
// RULE NAME : Native Libraries
// CATEGORY  : Platform
// DESCRIPTION: Application depends on Java Native Interface (JNI) libraries or
//              native system libraries that are compiled for specific operating
//              systems or processor architectures. This breaks container portability
//              and prevents deployment across different cloud platforms and regions.
// =============================================================================
package com.legacy.Platform;

public class NativeLibraries {

    // VIOLATION cr-java-0108: Static block loads native library from fixed local path
    static {
        // VIOLATION cr-java-0108: System.loadLibrary assumes .so/.dll on LD_LIBRARY_PATH
        System.loadLibrary("legacyencryption");

        // VIOLATION cr-java-0108: System.load with absolute OS-specific path
        System.load("/opt/legacyapp/lib/libpdfgenerator.so");
    }

    // VIOLATION cr-java-0108: native method declaration — JNI call into platform-specific library
    private native String encryptData(String plainText, byte[] keyBytes);

    // VIOLATION cr-java-0108: native method for hardware-accelerated image processing
    private native byte[] processImageNative(byte[] imageData, int width, int height);

    // VIOLATION cr-java-0108: native method calling Windows-only DLL
    private native int getWindowsRegistryValue(String keyPath, String valueName);

    // VIOLATION cr-java-0108: native method relying on OS-specific crypto hardware
    private native byte[] generateHsmKey(int keySize, String algorithm);

    public String encryptPayload(String data) {
        byte[] key = "hardcoded_key_32".getBytes();
        // VIOLATION cr-java-0108: Calling JNI native method — fails if .so not present in container
        return encryptData(data, key);
    }

    public byte[] renderPdfNative(byte[] htmlContent) {
        // VIOLATION cr-java-0108: PDF rendering via native library — architecture-specific binary
        return processImageNative(htmlContent, 0, 0);
    }

    // VIOLATION cr-java-0108: Runtime.loadLibrary inside method — lazy native load
    public void loadLegacyDecoder() {
        // VIOLATION cr-java-0108: Conditional load of architecture-specific native decoder
        String arch = System.getProperty("os.arch");
        if ("amd64".equals(arch)) {
            System.load("/usr/local/lib/x86_64/liblegacydecoder.so");
        } else if ("aarch64".equals(arch)) {
            System.load("/usr/local/lib/aarch64/liblegacydecoder.so");
        }
        // VIOLATION cr-java-0108: Missing cloud architectures (Graviton2, etc.) cause UnsatisfiedLinkError
    }

    // VIOLATION cr-java-0108: ProcessBuilder invoking OS-native executable
    public String invokeNativeExecutable(String inputFile) throws Exception {
        // VIOLATION cr-java-0108: Native executable — not present in minimal cloud container image
        ProcessBuilder pb = new ProcessBuilder(
                "/opt/legacyapp/bin/legacyprocessor", "--input", inputFile, "--format", "xml");
        pb.redirectErrorStream(true);
        Process proc = pb.start();
        String output = new String(proc.getInputStream().readAllBytes());
        proc.waitFor();
        return output;
    }

    // VIOLATION cr-java-0108: Loading SIMD-optimised native math library
    public void loadOptimisedMathLib() {
        // VIOLATION cr-java-0108: Platform-specific optimisation library — not in container image
        try {
            System.loadLibrary("legacymathsimd");
            System.out.println("SIMD native math library loaded.");
        } catch (UnsatisfiedLinkError e) {
            System.out.println("WARNING: Native lib unavailable — falling back to pure Java (slower).");
        }
    }
}
