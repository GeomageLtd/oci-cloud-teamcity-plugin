package com.gsolution.tcoci;

import jetbrains.buildServer.clouds.CloudErrorInfo;
import jetbrains.buildServer.clouds.CloudImage;
import jetbrains.buildServer.clouds.CloudInstance;
import jetbrains.buildServer.clouds.InstanceStatus;
import jetbrains.buildServer.serverSide.AgentDescription;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Date;
import java.util.Map;

public class OciCloudInstance implements CloudInstance {

    private final OciInstanceConfig config;
    private final OciCloudImage image;
    private volatile InstanceStatus status = InstanceStatus.STOPPED;
    private volatile Date startedTime = new Date();
    private volatile CloudErrorInfo errorInfo;

    public OciCloudInstance(@NotNull OciInstanceConfig config, @NotNull OciCloudImage image) {
        this.config = config;
        this.image = image;
    }

    @NotNull
    @Override
    public String getInstanceId() {
        return config.getDisplayName();
    }

    @NotNull
    @Override
    public String getName() {
        return config.getDisplayName();
    }

    @NotNull
    @Override
    public String getImageId() {
        return image.getId();
    }

    @NotNull
    @Override
    public CloudImage getImage() {
        return image;
    }

    @NotNull
    @Override
    public Date getStartedTime() {
        return startedTime;
    }

    @Nullable
    @Override
    public String getNetworkIdentity() {
        return config.getIpAddress();
    }

    @NotNull
    @Override
    public InstanceStatus getStatus() {
        return status;
    }

    @Nullable
    @Override
    public CloudErrorInfo getErrorInfo() {
        return errorInfo;
    }

    @Override
    public boolean containsAgent(@NotNull AgentDescription agent) {
        Map<String, String> params = agent.getConfigurationParameters();
        String instanceId = params.get(OciConstants.AGENT_PROP_INSTANCE_ID);
        if (instanceId != null) {
            // Match by display name or OCID
            if (config.getDisplayName().equals(instanceId) || config.getOcid().equals(instanceId)) {
                return true;
            }
        }
        // Fallback: match by agent name
        String agentName = agent.getAvailableParameters().get("teamcity.agent.name");
        if (config.getDisplayName().equals(agentName)) {
            return true;
        }
        // Fallback: match by IP
        String agentIp = params.get("teamcity.agent.hostAddress");
        return agentIp != null && agentIp.equals(config.getIpAddress());
    }

    public OciInstanceConfig getConfig() {
        return config;
    }

    public void setStatus(@NotNull InstanceStatus status) {
        this.status = status;
    }

    public void setStartedTime(@NotNull Date startedTime) {
        this.startedTime = startedTime;
    }

    public void setErrorInfo(@Nullable CloudErrorInfo errorInfo) {
        this.errorInfo = errorInfo;
    }
}
