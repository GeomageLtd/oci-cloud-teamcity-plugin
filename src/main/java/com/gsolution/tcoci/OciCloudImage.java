package com.gsolution.tcoci;

import jetbrains.buildServer.clouds.CloudErrorInfo;
import jetbrains.buildServer.clouds.CloudImage;
import jetbrains.buildServer.clouds.CloudInstance;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;

public class OciCloudImage implements CloudImage {

    private final OciInstanceConfig config;
    private final OciCloudInstance instance;

    public OciCloudImage(@NotNull OciInstanceConfig config) {
        this.config = config;
        this.instance = new OciCloudInstance(config, this);
    }

    @NotNull
    @Override
    public String getId() {
        return config.getDisplayName();
    }

    @NotNull
    @Override
    public String getName() {
        return config.getDisplayName();
    }

    @NotNull
    @Override
    public Collection<? extends CloudInstance> getInstances() {
        return Collections.singletonList(instance);
    }

    @Nullable
    @Override
    public CloudInstance findInstanceById(@NotNull String instanceId) {
        return instance.getInstanceId().equals(instanceId) ? instance : null;
    }

    @Nullable
    @Override
    public Integer getAgentPoolId() {
        return null;
    }

    @Nullable
    @Override
    public CloudErrorInfo getErrorInfo() {
        return null;
    }

    @NotNull
    public OciCloudInstance getInstance() {
        return instance;
    }
}
