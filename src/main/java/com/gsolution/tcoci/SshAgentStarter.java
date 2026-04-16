package com.gsolution.tcoci;

import com.intellij.openapi.diagnostic.Logger;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

public class SshAgentStarter {

    private static final Logger LOG = Logger.getInstance(SshAgentStarter.class.getName());
    private static final int TIMEOUT_SECONDS = 120;

    public void startAgent(String host, String user, String privateKeyPath) throws Exception {
        startAgent(host, user, privateKeyPath, "~/runAgent.sh");
    }

    public void startAgent(String host, String user, String privateKeyPath, String command) throws Exception {
        LOG.info("SSH connecting to " + user + "@" + host + " to run: " + command);

        ProcessBuilder pb = new ProcessBuilder(
                "ssh",
                "-o", "StrictHostKeyChecking=no",
                "-o", "ConnectTimeout=30",
                "-i", privateKeyPath,
                user + "@" + host,
                command
        );
        pb.redirectErrorStream(true);
        Process process = pb.start();

        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append('\n');
            }
        }

        boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            LOG.warn("SSH timed out after " + TIMEOUT_SECONDS + "s for " + host);
        }

        int exitCode = finished ? process.exitValue() : -1;
        LOG.info("SSH to " + host + " exit=" + exitCode + " output: " + output);

        if (exitCode != 0 && finished) {
            // Agent may already be running (exit code 1 from agent.sh start) — treat as success
            if (output.toString().contains("already running")) {
                LOG.info("Agent already running on " + host + ", treating as success");
            } else {
                throw new RuntimeException("SSH command failed with exit code " + exitCode + ": " + output);
            }
        }
    }
}
