package com.gsolution.tcoci;

import com.intellij.openapi.diagnostic.Logger;
import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Properties;

public class SshAgentStarter {

    private static final Logger LOG = Logger.getInstance(SshAgentStarter.class.getName());
    private static final int SSH_PORT = 22;
    private static final int CONNECT_TIMEOUT_MS = 30_000;
    private static final int CHANNEL_TIMEOUT_MS = 60_000;

    public void startAgent(String host, String user, String privateKeyPath) throws Exception {
        startAgent(host, user, privateKeyPath, "~/runAgent.sh");
    }

    public void startAgent(String host, String user, String privateKeyPath, String command) throws Exception {
        LOG.info("SSH connecting to " + user + "@" + host + " to run: " + command);

        JSch jsch = new JSch();
        jsch.addIdentity(privateKeyPath);

        Session session = jsch.getSession(user, host, SSH_PORT);
        Properties config = new Properties();
        config.put("StrictHostKeyChecking", "no");
        session.setConfig(config);
        session.setTimeout(CONNECT_TIMEOUT_MS);
        session.connect();

        try {
            ChannelExec channel = (ChannelExec) session.openChannel("exec");
            channel.setCommand(command);
            channel.setInputStream(null);
            channel.setErrStream(System.err);

            BufferedReader reader = new BufferedReader(new InputStreamReader(channel.getInputStream()));
            channel.connect(CHANNEL_TIMEOUT_MS);

            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append('\n');
            }

            channel.disconnect();
            LOG.info("SSH output from " + host + ": " + output);
        } finally {
            session.disconnect();
        }
    }
}
