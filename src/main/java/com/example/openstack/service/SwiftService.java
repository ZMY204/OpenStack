package com.example.openstack.service;

import com.example.openstack.config.OpenStackClientProvider;
import org.openstack4j.api.OSClient;
import org.openstack4j.core.transport.Payloads;
import org.openstack4j.model.common.Payload;
import org.openstack4j.model.storage.object.SwiftContainer;
import org.openstack4j.model.storage.object.SwiftObject;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SwiftService {

    private final OpenStackClientProvider clientProvider;

    public SwiftService(OpenStackClientProvider clientProvider) {
        this.clientProvider = clientProvider;
    }

    public List<String> listContainers() {
        OSClient.OSClientV3 os = clientProvider.getClient();
        List<? extends SwiftContainer> containers = os.objectStorage().containers().list();
        return containers.stream().map(SwiftContainer::getName).collect(Collectors.toList());
    }

    public List<String> listObjects(String container) {
        OSClient.OSClientV3 os = clientProvider.getClient();
        List<? extends SwiftObject> objects = os.objectStorage().objects().list(container);
        return objects.stream().map(SwiftObject::getName).collect(Collectors.toList());
    }

    public void uploadObject(String container, String objectName, MultipartFile file) throws Exception {
        OSClient.OSClientV3 os = clientProvider.getClient();
        try (InputStream in = file.getInputStream()) {
            Payload<InputStream> payload = Payloads.create(in);
            os.objectStorage().objects().put(container, objectName, payload);
        }
    }

    public InputStream downloadObject(String container, String objectName) {
        OSClient.OSClientV3 os = clientProvider.getClient();
        return os.objectStorage().objects().download(container, objectName).getInputStream();
    }

    public void deleteObject(String container, String objectName) {
        OSClient.OSClientV3 os = clientProvider.getClient();
        os.objectStorage().objects().delete(container, objectName);
    }
}
