package com.gsolution.tcoci;

import com.intellij.openapi.diagnostic.Logger;
import jetbrains.buildServer.clouds.*;
import jetbrains.buildServer.serverSide.AgentDescription;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OciCloudClient implements CloudClientEx {

    private static final Logger LOG = Logger.getInstance(OciCloudClient.class.getName());
    private static final long SSH_DELAY_MS = 30_000;

    private final OciCli cli;
    private final SshAgentStarter sshStarter;
    private final List<OciCloudImage> images;
    private final ExecutorService executor;

    public OciCloudClient(@NotNull CloudClientParameters params) {
        Map<String, String> p = params.getParameters();

        String cliPath = p.getOrDefault(OciConstants.PARAM_OCI_CLI_PATH, "oci");
        String configFile = p.getOrDefault(OciConstants.PARAM_OCI_CONFIG_PATH, "");
        String profile = p.getOrDefault(OciConstants.PARAM_OCI_PROFILE, "DEFAULT");
        String region = p.getOrDefault(OciConstants.PARAM_OCI_REGION, "");

        this.cli = new OciCli(cliPath, configFile, profile, region);
        this.sshStarter = new SshAgentStarter();
        this.executor = Executors.newCachedThreadPool();

        List<OciInstanceConfig> configs = OciInstanceConfig.fromParameters(params);
        this.images = new ArrayList<>();
        for (OciInstanceConfig cfg : configs) {
            OciCloudImage img = new OciCloudImage(cfg);
            // Sync initial status with actual OCI VM state
            try {
                String state = cli.getLifecycleState(cfg.getOcid());
                if ("RUNNING".equals(state)) {
                    img.getInstance().setStatus(InstanceStatus.RUNNING);
                    img.getInstance().setStartedTime(new Date());
                    LOG.info("OCI instance " + cfg.getDisplayName() + " is already RUNNING");
                }
            } catch (Exception e) {
                LOG.warn("Failed to check OCI state for " + cfg.getDisplayName() + ": " + e.getMessage());
            }
            images.add(img);
        }
        LOG.info("OCI Cloud Client created with " + images.size() + " VM image(s)");
    }

    @Override
    public boolean isInitialized() {
        return true;
    }

    @Nullable
    @Override
    public CloudImage findImageById(@NotNull String imageId) {
        for (OciCloudImage image : images) {
            if (image.getId().equals(imageId)) return image;
        }
        return null;
    }

    @Nullable
    @Override
    public CloudInstance findInstanceByAgent(@NotNull AgentDescription agent) {
        for (OciCloudImage image : images) {
            OciCloudInstance instance = image.getInstance();
            if (instance.containsAgent(agent)) return instance;
        }
        return null;
    }

    @NotNull
    @Override
    public Collection<? extends CloudImage> getImages() {
        return Collections.unmodifiableList(images);
    }

    @Nullable
    @Override
    public CloudErrorInfo getErrorInfo() {
        return null;
    }

    @Override
    public boolean canStartNewInstance(@NotNull CloudImage image) {
        OciCloudInstance instance = ((OciCloudImage) image).getInstance();
        InstanceStatus status = instance.getStatus();
        return status == InstanceStatus.STOPPED || status == InstanceStatus.ERROR;
    }

    @NotNull
    @Override
    public CloudInstance startNewInstance(@NotNull CloudImage image, @NotNull CloudInstanceUserData userData) {
        OciCloudImage ociImage = (OciCloudImage) image;
        OciCloudInstance instance = ociImage.getInstance();
        OciInstanceConfig config = instance.getConfig();

        instance.setStatus(InstanceStatus.SCHEDULED_TO_START);
        instance.setErrorInfo(null);
        instance.setStartedTime(new Date());

        executor.submit(() -> {
            try {
                instance.setStatus(InstanceStatus.STARTING);
                LOG.info("Starting OCI instance: " + config.getDisplayName() + " (" + config.getOcid() + ")");
                cli.startInstance(config.getOcid());

                if (config.isNeedsSshStart()) {
                    LOG.info("Waiting " + (SSH_DELAY_MS / 1000) + "s before SSH agent start on " + config.getIpAddress());
                    Thread.sleep(SSH_DELAY_MS);
                    sshStarter.startAgent(config.getIpAddress(), config.getSshUser(), config.getSshKeyPath());
                }

                instance.setStatus(InstanceStatus.RUNNING);
                LOG.info("OCI instance started: " + config.getDisplayName());
            } catch (Exception e) {
                LOG.warn("Failed to start OCI instance " + config.getDisplayName() + ": " + e.getMessage(), e);
                instance.setErrorInfo(new CloudErrorInfo(e.getMessage()));
                instance.setStatus(InstanceStatus.ERROR);
            }
        });

        return instance;
    }

    @Override
    public void restartInstance(@NotNull CloudInstance instance) {
        throw new UnsupportedOperationException("Restart not supported");
    }

    @Override
    public void terminateInstance(@NotNull CloudInstance cloudInstance) {
        OciCloudInstance instance = (OciCloudInstance) cloudInstance;
        OciInstanceConfig config = instance.getConfig();

        instance.setStatus(InstanceStatus.SCHEDULED_TO_STOP);

        executor.submit(() -> {
            try {
                instance.setStatus(InstanceStatus.STOPPING);
                LOG.info("Stopping OCI instance: " + config.getDisplayName() + " (" + config.getOcid() + ")");
                cli.stopInstance(config.getOcid());
                instance.setStatus(InstanceStatus.STOPPED);
                LOG.info("OCI instance stopped: " + config.getDisplayName());
            } catch (Exception e) {
                LOG.warn("Failed to stop OCI instance " + config.getDisplayName() + ": " + e.getMessage(), e);
                instance.setErrorInfo(new CloudErrorInfo(e.getMessage()));
                instance.setStatus(InstanceStatus.ERROR);
            }
        });
    }

    @Override
    public void dispose() {
        executor.shutdownNow();
    }

    @Nullable
    @Override
    public String generateAgentName(@NotNull AgentDescription agent) {
        return null;
    }
}
