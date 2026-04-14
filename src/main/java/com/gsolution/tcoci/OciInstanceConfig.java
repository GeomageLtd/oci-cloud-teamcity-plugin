package com.gsolution.tcoci;

import jetbrains.buildServer.clouds.CloudClientParameters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OciInstanceConfig {

    private final String ocid;
    private final String displayName;
    private final String ipAddress;
    private final boolean needsSshStart;
    private final String sshUser;
    private final String sshKeyPath;

    public OciInstanceConfig(String ocid, String displayName, String ipAddress,
                             boolean needsSshStart, String sshUser, String sshKeyPath) {
        this.ocid = ocid;
        this.displayName = displayName;
        this.ipAddress = ipAddress;
        this.needsSshStart = needsSshStart;
        this.sshUser = sshUser;
        this.sshKeyPath = sshKeyPath;
    }

    public static List<OciInstanceConfig> fromParameters(CloudClientParameters params) {
        List<OciInstanceConfig> configs = new ArrayList<>();
        Map<String, String> p = params.getParameters();
        for (int i = 0; i < 10; i++) {
            String prefix = OciConstants.PARAM_VM_PREFIX + i;
            String ocid = p.get(prefix + OciConstants.PARAM_VM_OCID);
            if (ocid == null || ocid.trim().isEmpty()) continue;

            String name = p.getOrDefault(prefix + OciConstants.PARAM_VM_NAME, "vm-" + i);
            String ip = p.getOrDefault(prefix + OciConstants.PARAM_VM_IP, "");
            boolean sshStart = "true".equalsIgnoreCase(p.get(prefix + OciConstants.PARAM_VM_SSH_START));
            String sshUser = p.getOrDefault(prefix + OciConstants.PARAM_VM_SSH_USER, "");
            String sshKeyPath = p.getOrDefault(prefix + OciConstants.PARAM_VM_SSH_KEY_PATH, "");

            configs.add(new OciInstanceConfig(ocid.trim(), name.trim(), ip.trim(),
                    sshStart, sshUser.trim(), sshKeyPath.trim()));
        }
        return configs;
    }

    public String getOcid() { return ocid; }
    public String getDisplayName() { return displayName; }
    public String getIpAddress() { return ipAddress; }
    public boolean isNeedsSshStart() { return needsSshStart; }
    public String getSshUser() { return sshUser; }
    public String getSshKeyPath() { return sshKeyPath; }
}
