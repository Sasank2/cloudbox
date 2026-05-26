package com.sasank.cloudbox.controller;

import com.sasank.cloudbox.entity.ObjectMetadata;
import com.sasank.cloudbox.service.ObjectMetadataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/objects")
public class ObjectMetadataController {

    private final ObjectMetadataService service;

    public ObjectMetadataController(ObjectMetadataService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ObjectMetadata> uploadObject(
            @RequestParam("file") MultipartFile file,
            @RequestParam("bucketName") String bucketName,
            @RequestParam("objectKey") String objectKey
    ) throws IOException {

        ObjectMetadata savedMetadata = service.uploadObject(file, bucketName, objectKey);

        return ResponseEntity.ok(savedMetadata);
    }
}