package com.sasank.cloudbox.repository;

import com.sasank.cloudbox.entity.ObjectMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ObjectMetadataRepository extends JpaRepository<ObjectMetadata, Long> {

    Optional<ObjectMetadata> findByBucketNameAndObjectKey(String bucketName, String objectKey);
    boolean existsByBucketNameAndObjectKey(String bucketName, String objectKey);
}