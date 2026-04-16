package com.gsolution.tcoci;

import com.intellij.openapi.diagnostic.Logger;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OciCli {

    private static final Logger LOG = Logger.getInstance(OciCli.class.getName());
    private static final long SUBPROCESS_TIMEOUT_SECONDS = 360;
    private static final Pattern LIFECYCLE_PATTERN = Pattern.compile("\"lifecycle-state\"\\s*:\\s*\"([^\"]+)\"");

    private final String cliPath;
    private final String configFile;
    private final String profile;
    private final String region;

    public OciCli(String cliPath, String configFile, String profile, String region) {
        this.cliPath = (cliPath == null || cliPath.trim().isEmpty()) ? "oci" : cliPath.trim();
        this.configFile = configFile;
        this.profile = profile;
        this.region = region;
    }

    public void startInstance(String ocid) throws Exception {
        // Check current state first — starting an already-running instance would fail
        String state = getLifecycleState(ocid);
        if ("RUNNING".equals(state)) {
            LOG.info("OCI instance " + ocid + " is already RUNNING, skipping start");
            return;
        }
        List<String> cmd = baseCommand("compute", "instance", "action");
        cmd.add("--action"); cmd.add("START");
        cmd.add("--instance-id"); cmd.add(ocid);
        cmd.add("--wait-for-state"); cmd.add("RUNNING");
        cmd.add("--max-wait-seconds"); cmd.add("300");
        execute(cmd);
    }

    public void stopInstance(String ocid) throws Exception {
        List<String> cmd = baseCommand("compute", "instance", "action");
        cmd.add("--action"); cmd.add("SOFTSTOP");
        cmd.add("--instance-id"); cmd.add(ocid);
        execute(cmd);
    }

    public String getLifecycleState(String ocid) throws Exception {
        List<String> cmd = baseCommand("compute", "instance", "get");
        cmd.add("--instance-id"); cmd.add(ocid);
        String output = execute(cmd);
        Matcher m = LIFECYCLE_PATTERN.matcher(output);
        if (m.find()) {
            return m.group(1);
        }
        throw new RuntimeException("Could not parse lifecycle-state from OCI CLI output");
    }

    private List<String> baseCommand(String... subcommand) {
        List<String> cmd = new ArrayList<>();
        cmd.add(cliPath);
        for (String s : subcommand) cmd.add(s);
        if (configFile != null && !configFile.isEmpty()) {
            cmd.add("--config-file"); cmd.add(configFile);
        }
        if (profile != null && !profile.isEmpty()) {
            cmd.add("--profile"); cmd.add(profile);
        }
        if (region != null && !region.isEmpty()) {
            cmd.add("--region"); cmd.add(region);
        }
        return cmd;
    }

    private String execute(List<String> command) throws Exception {
        LOG.info("OCI CLI: " + String.join(" ", command));
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();

        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append('\n');
            }
        }

        boolean finished = process.waitFor(SUBPROCESS_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new RuntimeException("OCI CLI timed out after " + SUBPROCESS_TIMEOUT_SECONDS + "s");
        }

        int exitCode = process.exitValue();
        String result = output.toString();
        LOG.info("OCI CLI exit=" + exitCode + " output=" + result);

        if (exitCode != 0) {
            throw new RuntimeException("OCI CLI exited with code " + exitCode + ": " + result);
        }
        return result;
    }
}
