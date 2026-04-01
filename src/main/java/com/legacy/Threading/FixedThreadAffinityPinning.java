// =============================================================================
// RULE ID   : cr-java-0114
// RULE NAME : Fixed Thread Affinity/Pinning
// CATEGORY  : Threading
// DESCRIPTION: Application attempts to bind threads to specific CPU cores or assumes
//              thread affinity with physical hardware using system-level thread
//              pinning or processor-specific optimizations. Cloud containers have
//              dynamic CPU allocation that doesn't guarantee specific core assignments.
// =============================================================================
package com.legacy.Threading;

import java.util.concurrent.*;

public class FixedThreadAffinityPinning {

    // VIOLATION cr-java-0114: Hard-coded CPU core count — assumes bare-metal server spec
    private static final int EXPECTED_CPU_CORES = 32;

    // VIOLATION cr-java-0114: Creating one thread per physical core — assumes dedicated CPUs
    public void initCpuPinnedWorkers() {
        int cores = Runtime.getRuntime().availableProcessors();
        // VIOLATION cr-java-0114: Assuming availableProcessors reflects real physical cores in container
        System.out.println("Detected " + cores + " cores — creating pinned workers.");

        ExecutorService pool = Executors.newFixedThreadPool(EXPECTED_CPU_CORES);
        for (int i = 0; i < EXPECTED_CPU_CORES; i++) {
            final int coreId = i;
            pool.submit(() -> {
                // VIOLATION cr-java-0114: Attempting to pin thread to specific CPU via JNI hint
                pinThreadToCore(coreId);
                System.out.println("Worker pinned to core: " + coreId);
            });
        }
    }

    // VIOLATION cr-java-0114: JNI call to set processor affinity — OS-specific, fails in containers
    private native void pinThreadToCore(int coreId);

    // VIOLATION cr-java-0114: Thread priority assumptions tied to OS scheduling — unreliable in cloud
    public Thread createHighPriorityWorker(Runnable task) {
        Thread t = new Thread(task);
        // VIOLATION cr-java-0114: MAX_PRIORITY assumes OS-level priority scheduling
        t.setPriority(Thread.MAX_PRIORITY);
        t.setName("cpu-affinity-worker");
        return t;
    }

    // VIOLATION cr-java-0114: ProcessBuilder calling taskset — Linux CPU affinity command
    public void setAffinityViaTaskset(long pid, int cpuMask) throws Exception {
        // VIOLATION cr-java-0114: taskset is a Linux OS command — not available in all containers
        ProcessBuilder pb = new ProcessBuilder(
                "taskset", "-p", String.format("%x", cpuMask), String.valueOf(pid));
        Process p = pb.start();
        int exit = p.waitFor();
        System.out.println("taskset exit code: " + exit + " (may fail in container)");
    }

    // VIOLATION cr-java-0114: Hard-coded NUMA node assumption for memory allocation
    public void allocateOnNumaNode(int numaNode) throws Exception {
        // VIOLATION cr-java-0114: numactl command assumes NUMA hardware topology — absent in cloud VMs
        ProcessBuilder pb = new ProcessBuilder(
                "numactl", "--membind=" + numaNode, "--cpunodebind=" + numaNode,
                "java", "-jar", "/opt/legacyapp/processor.jar");
        pb.start();
    }

    // VIOLATION cr-java-0114: Runtime.availableProcessors() used for hard-coded batch partitioning
    public int calculateBatchPartitions() {
        // VIOLATION cr-java-0114: Partitioning keyed to CPU count — inaccurate with cgroups CPU limits
        return Runtime.getRuntime().availableProcessors() * 4;
    }
}
