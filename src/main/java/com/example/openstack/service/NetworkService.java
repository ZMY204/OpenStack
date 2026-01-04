package com.example.openstack.service;

import com.example.openstack.config.OpenStackClientProvider;
import org.openstack4j.api.OSClient;
import org.openstack4j.model.network.Network;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NetworkService {

    private final OpenStackClientProvider clientProvider;

    public NetworkService(OpenStackClientProvider clientProvider) {
        this.clientProvider = clientProvider;
    }

    public List<String> listNetworks() {
        OSClient.OSClientV3 os = clientProvider.getClient();
        List<? extends Network> nets = os.networking().network().list();
        return nets.stream().map(n -> n.getName() + " (" + n.getId() + ")").collect(Collectors.toList());
    }
}
