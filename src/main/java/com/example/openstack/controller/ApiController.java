package com.example.openstack.controller;

import com.example.openstack.service.NetworkService;
import com.example.openstack.service.NovaService;
import com.example.openstack.service.SwiftService;
import org.openstack4j.model.compute.Server;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final SwiftService swiftService;
    private final NovaService novaService;
    private final NetworkService networkService;

    public ApiController(SwiftService swiftService, NovaService novaService, NetworkService networkService) {
        this.swiftService = swiftService;
        this.novaService = novaService;
        this.networkService = networkService;
    }

    // Swift
    @GetMapping("/swift/containers")
    public List<String> listContainers() {
        return swiftService.listContainers();
    }

    @GetMapping("/swift/{container}/objects")
    public List<String> listObjects(@PathVariable String container) {
        return swiftService.listObjects(container);
    }

    @PostMapping("/swift/{container}/upload")
    public ResponseEntity<String> upload(@PathVariable String container,
                                         @RequestParam("file") MultipartFile file,
                                         @RequestParam(value = "name", required = false) String name) throws Exception {
        String objectName = (name == null || name.isBlank()) ? file.getOriginalFilename() : name;
        swiftService.uploadObject(container, objectName, file);
        return ResponseEntity.ok("uploaded: " + objectName);
    }

    @GetMapping("/swift/{container}/download/{objectName:.+}")
    public ResponseEntity<byte[]> download(@PathVariable String container,
                                           @PathVariable String objectName) throws Exception {
        InputStream in = swiftService.downloadObject(container, objectName);
        byte[] bytes = in.readAllBytes();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + objectName + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bytes);
    }

    @DeleteMapping("/swift/{container}/object/{objectName:.+}")
    public ResponseEntity<String> deleteObject(@PathVariable String container,
                                               @PathVariable String objectName) {
        swiftService.deleteObject(container, objectName);
        return ResponseEntity.ok("deleted");
    }

    // Nova
    @GetMapping("/nova/servers")
    public List<String> listServers() {
        return novaService.listServers();
    }

    @GetMapping("/nova/servers/{id}")
    public Server getServer(@PathVariable String id) {
        return novaService.getServer(id);
    }

    @DeleteMapping("/nova/servers/{id}")
    public String deleteServer(@PathVariable String id) {
        novaService.deleteServer(id);
        return "deleted";
    }

    // Network
    @GetMapping("/network/networks")
    public List<String> listNetworks() {
        return networkService.listNetworks();
    }
}
