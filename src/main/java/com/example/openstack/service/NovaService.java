package com.example.openstack.service;

import com.example.openstack.config.OpenStackClientProvider;
import org.openstack4j.api.OSClient;
import org.openstack4j.model.compute.Server;
import org.openstack4j.model.compute.actions.LiveMigrateOptions;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NovaService {

    private final OpenStackClientProvider clientProvider;

    public NovaService(OpenStackClientProvider clientProvider) {
        this.clientProvider = clientProvider;
    }

    public List<String> listServers() {
        OSClient.OSClientV3 os = clientProvider.getClient();
        List<? extends Server> servers = os.compute().servers().list();
        return servers.stream()
                .map(s -> String.format("%s (%s) - status=%s", s.getName(), s.getId(), s.getStatus()))
                .collect(Collectors.toList());
    }

    public Server getServer(String serverId) {
        OSClient.OSClientV3 os = clientProvider.getClient();
        return os.compute().servers().get(serverId);
    }

    public void deleteServer(String serverId) {
        OSClient.OSClientV3 os = clientProvider.getClient();
        os.compute().servers().delete(serverId);
    }

    public void liveMigrate(String serverId, String host) {
        OSClient.OSClientV3 os = clientProvider.getClient();
        os.compute().servers().liveMigrate(serverId, LiveMigrateOptions.create().host(host).blockMigration(false));
    }
}
