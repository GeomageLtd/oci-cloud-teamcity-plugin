package com.gsolution.tcoci;

import jetbrains.buildServer.clouds.*;
import jetbrains.buildServer.serverSide.AgentDescription;
import jetbrains.buildServer.serverSide.PropertiesProcessor;
import jetbrains.buildServer.web.openapi.PluginDescriptor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class OciCloudClientFactory implements CloudClientFactory {

    private final String editProfileUrl;

    public OciCloudClientFactory(@NotNull CloudRegistrar registrar,
                                  @NotNull PluginDescriptor pluginDescriptor) {
        System.out.println("OCI-CLOUD-PLUGIN: OciCloudClientFactory constructor called");
        this.editProfileUrl = pluginDescriptor.getPluginResourcesPath("oci-cloud/profile-settings.jsp");
        System.out.println("OCI-CLOUD-PLUGIN: editProfileUrl = " + editProfileUrl);
        registrar.registerCloudFactory(this);
        System.out.println("OCI-CLOUD-PLUGIN: Factory registered with cloud code: " + getCloudCode());
    }

    @NotNull
    @Override
    public String getCloudCode() {
        return OciConstants.CLOUD_CODE;
    }

    @NotNull
    @Override
    public String getDisplayName() {
        return "OCI VM";
    }

    @Nullable
    @Override
    public String getEditProfileUrl() {
        return editProfileUrl;
    }

    @NotNull
    @Override
    public Map<String, String> getInitialParameterValues() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put(OciConstants.PARAM_OCI_CONFIG_PATH, "~/.oci/config");
        defaults.put(OciConstants.PARAM_OCI_PROFILE, "DEFAULT");
        defaults.put(OciConstants.PARAM_OCI_REGION, "");
        return defaults;
    }

    @NotNull
    @Override
    public PropertiesProcessor getPropertiesProcessor() {
        return properties -> Collections.emptyList();
    }

    @Override
    public boolean canBeAgentOfType(@NotNull AgentDescription agent) {
        // Match agents that have our custom property OR known agent names
        if (agent.getConfigurationParameters().containsKey(OciConstants.AGENT_PROP_INSTANCE_ID)) {
            return true;
        }
        // TODO: agent names should be moved to cloud profile configuration parameters
        String agentName = agent.getAvailableParameters().get("teamcity.agent.name");
        return "centos-7-build".equals(agentName) || "windows-build".equals(agentName);
    }

    @NotNull
    @Override
    public CloudClientEx createNewClient(@NotNull CloudState state, @NotNull CloudClientParameters params) {
        return new OciCloudClient(params);
    }
}
