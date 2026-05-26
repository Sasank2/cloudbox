CloudBox — Distributed Object Storage Project

1. Project Overview

CloudBox is a backend project inspired by Amazon S3/object storage systems. The goal is to build a simplified object storage service where users can upload, store, retrieve, view metadata for, and delete files.

This project will start as a simple single-node Spring Boot application and gradually evolve into a distributed storage system with placement logic, replication, failure handling, and observability.

The main purpose of this project is to learn practical backend engineering skills:

* Java and Spring Boot REST API development
* File upload and download handling
* Local disk storage
* PostgreSQL metadata storage
* Object storage concepts
* Service layering: controller, service, repository
* Later: consistent hashing, replication, health checks, metrics, and distributed-system tradeoffs

⸻

2. What We Are Building

At a high level, the application will behave like a small version of S3.

A user should be able to:

1. Upload a file
2. Store the actual file on local disk
3. Store file metadata in PostgreSQL
4. Fetch metadata for the uploaded file
5. Download the file
6. Delete the file and its metadata

The important design idea is:

PostgreSQL stores metadata only.
Local disk stores the actual file bytes.

This separation is important because real object storage systems do not store large object bytes directly inside the metadata database.

⸻

3. Current Phase

We are currently in Phase 1: Single-Node Object Storage.

In this phase, we are not building distributed behavior yet.

We are not adding:

* Multiple storage nodes
* Consistent hashing
* Replication
* Gossip/failure detection
* Multipart upload
* Authentication
* Prometheus/Grafana
* Docker Compose cluster setup

The current goal is to build the simplest working version first.

⸻

4. Phase 1 Goal

The first goal is:

Build a Spring Boot application that can upload, store, retrieve, and delete files.

The application should support these basic operations:

POST   /api/objects              -> upload a file
GET    /api/objects/{id}         -> get file metadata
GET    /api/objects/{id}/download -> download the actual file
DELETE /api/objects/{id}         -> delete file and metadata

Once these APIs work correctly, Phase 1 is complete.

⸻

5. Phase 1 Architecture

Client / Postman
      |
      v
Spring Boot Application
      |
      |-- ObjectController
      |-- ObjectService
      |-- ObjectMetadataRepository
      |
      |-- PostgreSQL
      |     stores file metadata
      |
      |-- Local Disk
            stores actual uploaded files

The Spring Boot app receives the file from Postman using multipart/form-data.

Then it performs two actions:

1. Saves the file bytes to a local folder
2. Saves the metadata record in PostgreSQL

⸻

6. Phase 1 API Details

6.1 Upload File

Endpoint:

POST /api/objects

Request type:

multipart/form-data

Postman body fields:

Key	Type	Example Value
file	File	q4.csv
bucketName	Text	reports
objectKey	Text	q4.csv

Expected behavior:

1. Receive the uploaded file
2. Create a local storage path
3. Save the file to disk
4. Generate metadata such as size, content type, and ETag/checksum
5. Save metadata in PostgreSQL
6. Return saved object metadata as response

Example response:

{
  "id": 1,
  "bucketName": "reports",
  "objectKey": "q4.csv",
  "originalFileName": "q4.csv",
  "contentType": "text/csv",
  "sizeBytes": 24512,
  "storagePath": "cloudbox-data/reports/q4.csv",
  "etag": "abc123",
  "createdAt": "2026-05-21T12:30:00"
}

⸻

6.2 Get Metadata

Endpoint:

GET /api/objects/{id}

Purpose:

Returns only metadata, not the actual file content.

Example response:

{
  "id": 1,
  "bucketName": "reports",
  "objectKey": "q4.csv",
  "originalFileName": "q4.csv",
  "contentType": "text/csv",
  "sizeBytes": 24512,
  "storagePath": "cloudbox-data/reports/q4.csv",
  "etag": "abc123"
}

This is similar in idea to S3 HEAD Object, but simplified for our project.

⸻

6.3 Download File

Endpoint:

GET /api/objects/{id}/download

Purpose:

Returns the actual file bytes to the client.

Expected behavior:

1. Find metadata by ID
2. Read the file from local disk
3. Return it as a downloadable HTTP response

⸻

6.4 Delete File

Endpoint:

DELETE /api/objects/{id}

Expected behavior:

1. Find metadata by ID
2. Delete the physical file from local disk
3. Delete metadata from PostgreSQL
4. Return a success message

Example response:

{
  "message": "Object deleted successfully"
}

⸻

7. Metadata Table Design

Table name:

object_metadata

Recommended fields:

id
bucket_name
object_key
original_file_name
content_type
size_bytes
storage_path
etag
created_at
updated_at

Recommended unique constraint:

unique(bucket_name, object_key)

This prevents duplicate object keys inside the same bucket.

Example:

bucket_name = reports
object_key  = q4.csv

The same object key may exist in a different bucket, but not in the same bucket.

⸻

8. Local Disk Storage Design

For Phase 1, files can be stored in a local folder.

Example folder structure:

cloudbox-data/
  reports/
    q4.csv
  images/
    profile.png

For now, simple storage is fine.

Later, we can improve this by using safer generated file names to avoid conflicts and path issues.

⸻

9. Main Java Components

Controller Layer

Handles HTTP requests.

Expected class:

ObjectController.java

Responsibilities:

* Accept upload request
* Accept metadata request
* Accept download request
* Accept delete request
* Return proper HTTP responses

⸻

Service Layer

Contains business logic.

Expected class:

ObjectService.java

Responsibilities:

* Validate request
* Save file to disk
* Generate metadata
* Call repository to save metadata
* Read file from disk
* Delete file and metadata

⸻

Repository Layer

Handles database access.

Expected class:

ObjectMetadataRepository.java

Responsibilities:

* Save metadata
* Find metadata by ID
* Delete metadata
* Check if object exists

⸻

Entity/Model Layer

Represents the database table.

Expected class:

ObjectMetadata.java

Responsibilities:

* Map Java fields to PostgreSQL columns
* Represent metadata for stored objects

⸻

10. Recommended Tech Stack for Phase 1

Java 21
Spring Boot 3.x
Spring Web
Spring Data JPA
PostgreSQL
Maven
Postman
Local disk storage

Optional later:

Docker
JUnit 5
Testcontainers
Spring Boot Actuator
Prometheus
Grafana

⸻

11. Step 1 Success Checklist

Phase 1 is successful when all of the following work:

* I can upload a file using Postman
* The file is saved on local disk
* Metadata is saved in PostgreSQL
* I can fetch metadata using GET
* I can download the uploaded file
* I can delete the file
* Deleting removes both metadata and the actual file

⸻

12. What We Should Avoid Right Now

To keep the project manageable, we should avoid these features in Phase 1:

Consistent hashing
Replication
Multiple storage nodes
Authentication
Multipart upload
Presigned URLs
RocksDB
Prometheus/Grafana
Kubernetes
S3 SDK compatibility

These are useful later, but adding them now will make the project too complex before the basic foundation is ready.

⸻

13. Future Phases

Phase 2 — Multiple Local Storage Nodes

Simulate multiple storage nodes using local folders:

storage-node-1/
storage-node-2/
storage-node-3/

Use simple hashing first:

hash(bucket + objectKey) % numberOfNodes

⸻

Phase 3 — Consistent Hashing

Replace modulo hashing with consistent hashing and virtual nodes.

Goal:

Reduce object movement when adding or removing nodes.

⸻

Phase 4 — Replication

Store multiple copies of each object.

Example:

primary: node-1
replica: node-2
replica: node-3

⸻

Phase 5 — Failure Handling

If the primary node is unavailable, read from a replica.

Add health checks for storage nodes.

⸻

Phase 6 — Observability

Add metrics:

upload latency
download latency
request count
storage used per node
replication failures
node health

Use:

Spring Boot Actuator
Micrometer
Prometheus
Grafana

⸻

Phase 7 — Multipart Upload

Support large file uploads by splitting a file into multiple parts.

Example flow:

Create upload session
Upload part 1
Upload part 2
Upload part 3
Complete upload

⸻

14. Current Immediate Next Step

The immediate next step is to create the Spring Boot project and implement the upload API.

First target endpoint:

POST /api/objects

Postman should send:

Body -> form-data
file       File    sample.txt
bucketName Text    reports
objectKey  Text    sample.txt

The app should save the file locally and return metadata.

Once this works, we will add metadata GET, download, and delete APIs.
