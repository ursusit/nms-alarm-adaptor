package org.bes.cmp.server.dto;

import java.time.LocalDateTime;
import java.util.Arrays;

public class ResourseDataDTO { //综资数据管理模型

    private String container_name;
    private String container_ip;
    private Integer container_port;
    private String pod_name;
    private String service_name;
    private String service_ip;
    private Integer service_port;
    private String node_ip;
    private Integer node_port;
    private String namespace;
    private String cluster;
    private String application_name;
    private String team;
    private String organization;
    private String group_id;
    private String description;
    private LocalDateTime create_time;
    private String create_by;
    private LocalDateTime update_time;
    private String update_by;

    public static String[] getHeader() {
        String[] header = new String[19];
        header[0] = "容器名称";
        header[1] = "容器IP地址";
        header[2] = "容器端口";
        header[3] = "Pod名称";
        header[4] = "Service名称";
        header[5] = "Service IP地址";
        header[6] = "Service 端口";
        header[7] = "节点IP地址";
        header[8] = "节点端口";
        header[9] = "使用的名字空间";
        header[10] = "所属集群";
        header[11] = "所属应用";
        header[12] = "所属团队";
        header[13] = "所属组织";
        header[14] = "班组ID";
        header[15] = "描述信息";
        header[16] = "创建时间";
        header[17] = "创建人";
        header[18] = "最后修改时间";
        header[19] = "修改人";
        return header;
    }

    public String[] toArray() {
        String[] result = new String[19]; // 初始化数组，避免在条件语句中重复初始化
        result[0] = container_name != null ? container_name : "";
        result[1] = container_ip != null ? container_ip : "";
        result[2] = container_port != null ? container_port.toString() : "";
        result[3] = pod_name != null ? pod_name : "";
        result[4] = service_name != null ? service_name : "";
        result[5] = service_ip != null ? service_ip : "";
        result[6] = service_port != null ? service_port.toString() : "";
        result[7] = node_ip != null ? node_ip : "";
        result[8] = node_port != null ? node_port.toString() : "";
        result[9] = namespace != null ? namespace : "";
        result[10] = cluster != null ? cluster : "";
        result[11] = application_name != null ? application_name : "";
        result[12] = team != null ? team : "";
        result[13] = organization != null ? organization : "";
        result[14] = group_id != null ? group_id : "";
        result[15] = description != null ? description : "";
        result[16] = create_time != null ? create_time.toString() : "";
        result[17] = create_by != null ? create_by : "";
        result[18] = update_time != null ? update_time.toString() : "";
        result[19] = update_by != null ? update_by : "";
        // 返回数组时要确保数组的长度正确，因为我们在初始化时可能没有使用到数组的全部长度。
        return Arrays.copyOf(result, 19);
    }

    public String getContainer_name() {
        return container_name;
    }

    public void setContainer_name(String container_name) {
        this.container_name = container_name;
    }

    public String getContainer_ip() {
        return container_ip;
    }

    public void setContainer_ip(String container_ip) {
        this.container_ip = container_ip;
    }

    public Integer getContainer_port() {
        return container_port;
    }

    public void setContainer_port(Integer container_port) {
        this.container_port = container_port;
    }

    public String getPod_name() {
        return pod_name;
    }

    public void setPod_name(String pod_name) {
        this.pod_name = pod_name;
    }

    public String getService_name() {
        return service_name;
    }

    public void setService_name(String service_name) {
        this.service_name = service_name;
    }

    public String getService_ip() {
        return service_ip;
    }

    public void setService_ip(String service_ip) {
        this.service_ip = service_ip;
    }

    public Integer getService_port() {
        return service_port;
    }

    public void setService_port(Integer service_port) {
        this.service_port = service_port;
    }

    public String getNode_ip() {
        return node_ip;
    }

    public void setNode_ip(String node_ip) {
        this.node_ip = node_ip;
    }

    public Integer getNode_port() {
        return node_port;
    }

    public void setNode_port(Integer node_port) {
        this.node_port = node_port;
    }

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public String getCluster() {
        return cluster;
    }

    public void setCluster(String cluster) {
        this.cluster = cluster;
    }

    public String getApplication_name() {
        return application_name;
    }

    public void setApplication_name(String application_name) {
        this.application_name = application_name;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getGroup_id() {
        return group_id;
    }

    public void setGroup_id(String group_id) {
        this.group_id = group_id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreate_time() {
        return create_time;
    }

    public void setCreate_time(LocalDateTime create_time) {
        this.create_time = create_time;
    }

    public String getCreate_by() {
        return create_by;
    }

    public void setCreate_by(String create_by) {
        this.create_by = create_by;
    }

    public LocalDateTime getUpdate_time() {
        return update_time;
    }

    public void setUpdate_time(LocalDateTime update_time) {
        this.update_time = update_time;
    }

    public String getUpdate_by() {
        return update_by;
    }

    public void setUpdate_by(String update_by) {
        this.update_by = update_by;
    }

}
