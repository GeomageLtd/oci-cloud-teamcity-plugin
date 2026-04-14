<%@ taglib prefix="props" tagdir="/WEB-INF/tags/props" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<table class="runnerFormTable">
    <tr>
        <th><label for="ociConfigPath">OCI Config Path:</label></th>
        <td>
            <props:textProperty name="ociConfigPath" className="longField"/>
            <span class="smallNote">Path to OCI CLI config file (e.g. ~/.oci/config)</span>
        </td>
    </tr>
    <tr>
        <th><label for="ociProfile">OCI Profile:</label></th>
        <td>
            <props:textProperty name="ociProfile" className="longField"/>
            <span class="smallNote">OCI config profile name (e.g. DEFAULT)</span>
        </td>
    </tr>
    <tr>
        <th><label for="ociRegion">OCI Region:</label></th>
        <td>
            <props:textProperty name="ociRegion" className="longField"/>
            <span class="smallNote">OCI region identifier (e.g. us-ashburn-1)</span>
        </td>
    </tr>
    <tr>
        <th><label for="ociCliPath">OCI CLI Path:</label></th>
        <td>
            <props:textProperty name="ociCliPath" className="longField"/>
            <span class="smallNote">Path to oci CLI binary (leave empty for default 'oci')</span>
        </td>
    </tr>
</table>

<h3>VM 0 (CentOS / Linux)</h3>
<table class="runnerFormTable">
    <tr>
        <th><label for="vm.0.ocid">OCID:</label></th>
        <td><props:textProperty name="vm.0.ocid" className="longField"/></td>
    </tr>
    <tr>
        <th><label for="vm.0.name">Display Name:</label></th>
        <td><props:textProperty name="vm.0.name" className="longField"/></td>
    </tr>
    <tr>
        <th><label for="vm.0.ip">IP Address:</label></th>
        <td><props:textProperty name="vm.0.ip" className="longField"/></td>
    </tr>
    <tr>
        <th><label for="vm.0.sshStart">SSH Agent Start:</label></th>
        <td><props:checkboxProperty name="vm.0.sshStart"/><label for="vm.0.sshStart">Start TC agent via SSH after VM boot</label></td>
    </tr>
    <tr>
        <th><label for="vm.0.sshUser">SSH User:</label></th>
        <td><props:textProperty name="vm.0.sshUser" className="longField"/></td>
    </tr>
    <tr>
        <th><label for="vm.0.sshKeyPath">SSH Key Path:</label></th>
        <td><props:textProperty name="vm.0.sshKeyPath" className="longField"/></td>
    </tr>
</table>

<h3>VM 1 (Windows)</h3>
<table class="runnerFormTable">
    <tr>
        <th><label for="vm.1.ocid">OCID:</label></th>
        <td><props:textProperty name="vm.1.ocid" className="longField"/></td>
    </tr>
    <tr>
        <th><label for="vm.1.name">Display Name:</label></th>
        <td><props:textProperty name="vm.1.name" className="longField"/></td>
    </tr>
    <tr>
        <th><label for="vm.1.ip">IP Address:</label></th>
        <td><props:textProperty name="vm.1.ip" className="longField"/></td>
    </tr>
    <tr>
        <th><label for="vm.1.sshStart">SSH Agent Start:</label></th>
        <td><props:checkboxProperty name="vm.1.sshStart"/><label for="vm.1.sshStart">Start TC agent via SSH after VM boot</label></td>
    </tr>
    <tr>
        <th><label for="vm.1.sshUser">SSH User:</label></th>
        <td><props:textProperty name="vm.1.sshUser" className="longField"/></td>
    </tr>
    <tr>
        <th><label for="vm.1.sshKeyPath">SSH Key Path:</label></th>
        <td><props:textProperty name="vm.1.sshKeyPath" className="longField"/></td>
    </tr>
</table>
