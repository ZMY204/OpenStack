package com.example.openstack.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "openstack.auth")
public class OpenStackProperties {
    private String url;
    private String username;
    private String password;
    private String domain;
    private String project;
    private String region;

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public String getProject() { return project; }
    public void setProject(String project) { this.project = project; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
}
