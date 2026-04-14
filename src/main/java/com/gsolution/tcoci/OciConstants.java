package com.gsolution.tcoci;

public final class OciConstants {

    public static final String CLOUD_CODE = "OciVm";

    public static final String PARAM_OCI_CONFIG_PATH = "ociConfigPath";
    public static final String PARAM_OCI_PROFILE = "ociProfile";
    public static final String PARAM_OCI_REGION = "ociRegion";
    public static final String PARAM_OCI_CLI_PATH = "ociCliPath";

    // Per-VM parameter key prefixes (vm.0.*, vm.1.*)
    public static final String PARAM_VM_PREFIX = "vm.";
    public static final String PARAM_VM_OCID = ".ocid";
    public static final String PARAM_VM_NAME = ".name";
    public static final String PARAM_VM_IP = ".ip";
    public static final String PARAM_VM_SSH_START = ".sshStart";
    public static final String PARAM_VM_SSH_USER = ".sshUser";
    public static final String PARAM_VM_SSH_KEY_PATH = ".sshKeyPath";

    // Agent property for cloud instance identification
    public static final String AGENT_PROP_INSTANCE_ID = "teamcity.cloud.instance.id";

    private OciConstants() {}
}
