package com.sasank.cloudbox.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.sasank.cloudbox.entity.ObjectMetadata;
import com.sasank.cloudbox.repository.ObjectMetadataRepository;

@Service
public class ObjectMetadataService {

    private final ObjectMetadataRepository repository;
    private final String storagePath = "cloudbox-data"; 

    public ObjectMetadataService(ObjectMetadataRepository repository){
        this.repository = repository;
    }

    public ObjectMetadata uploadObject(MultipartFile file, String bucketName, String objectKey) throws IOException{
        
        if(file.isEmpty()){
            throw new RuntimeException("File is empty");
        }

        boolean exists = repository.existsByBucketNameAndObjectKey(bucketName, objectKey);
        if(exists){
            throw new RuntimeException("Object already exist in the bucket with same key");
        }

        Path bucketPath = Paths.get(storagePath, bucketName);// creating path
        Files.createDirectories(bucketPath);

        Path filePath = bucketPath.resolve(objectKey);
        Files.copy(file.getInputStream(), filePath);

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setBucketName(bucketName);
        metadata.setObjectKey(objectKey);
        metadata.setOriginalFileName(file.getOriginalFilename());
        metadata.setContentType(file.getContentType());
        metadata.setSizeBytes(file.getSize());
        metadata.setStoragePath(filePath.toString());

        return repository.save(metadata);
    }

    
}
