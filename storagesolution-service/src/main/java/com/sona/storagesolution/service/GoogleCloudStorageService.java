package com.sona.storagesolution.service;

import com.google.api.gax.paging.Page;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.*;
import com.sona.storagesolution.entity.DBFile;
import com.sona.storagesolution.model.FileResponse;
import com.sona.storagesolution.model.FileUploadSuccessEvent;
import com.sona.storagesolution.repository.DBFileRepository;
import com.sona.storagesolution.service.pubsub.PublisherService;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
public class GoogleCloudStorageService implements FilesStorageService{

    @Value("${spring.cloud.gcp.project-id}")
    private String projectId;

    @Value("${spring.cloud.gcp.storage.bucket}")
    private String bucketName;

    @Value("${spring.cloud.gcp.credentials.location}")
    private String credentialsPath;

    @Autowired
    private PublisherService publisherService;
    private final KafkaTemplate<String, List<FileUploadSuccessEvent>> kafkaTemplate;

    private Storage storage;
    private final DBFileRepository dbFileRepository;
    private static final Logger logger = LoggerFactory.getLogger(GoogleCloudStorageService.class);

    @PostConstruct
    public void init() throws IOException {
        String path = credentialsPath;
        if (path.startsWith("classpath:")) {
            path = path.substring("classpath:".length());
        }
        storage = StorageOptions.newBuilder()
                .setProjectId(projectId)
                .setCredentials(ServiceAccountCredentials.fromStream(
                        new ClassPathResource(path).getInputStream()))
                .build()
                .getService();
    }


    @Override
    public FileResponse save(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }

        String originalFilename = file.getOriginalFilename();
        String fileName = UUID.randomUUID() + "_" + originalFilename;

        BlobId blobId = BlobId.of(bucketName, fileName);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                .setContentType(file.getContentType())
                .build();

        storage.create(blobInfo, file.getBytes());
        String publicUrl = String.format("https://storage.googleapis.com/%s/%s", bucketName, fileName);
        return new FileResponse(originalFilename, publicUrl, getSignedUrl(fileName).toString());
    }

    @Override
    public List<FileResponse> loadAll() {
        Page<Blob> blobs = storage.list(bucketName);
        Iterable<Blob> blobIterable = blobs.iterateAll();

        return StreamSupport.stream(blobIterable.spliterator(), false)
                .map(blob -> {
                    String fileName = blob.getName();
                    String originalFilename = fileName.contains("_")
                        ? fileName.substring(fileName.indexOf("_") + 1)
                        : fileName;
                    return new FileResponse(originalFilename,
                            String.format("https://storage.googleapis.com/%s/%s", bucketName, fileName),
                            getSignedUrl(fileName).toString());
                })
                .collect(Collectors.toList());
    }

    private URL getSignedUrl(String objectName) {
        BlobInfo blobInfo = BlobInfo.newBuilder(bucketName, objectName).build();
        return storage.signUrl(
                blobInfo,
                15, TimeUnit.MINUTES,
                Storage.SignUrlOption.withV2Signature()
        );
    }

    @Override
    public boolean delete(String filename) {
        BlobId blobId = BlobId.of(bucketName, filename);
        return storage.delete(blobId);
    }

    @Override
    public Resource load(String filename) {
        Blob blob = storage.get(BlobId.of(bucketName, filename));
        if (blob == null || !blob.exists()) {
            throw new RuntimeException("File not found: " + filename);
        }

        try {
            byte[] content = blob.getContent();
            return new org.springframework.core.io.ByteArrayResource(content);
        } catch (StorageException e) {
            throw new RuntimeException("Failed to load file: " + filename, e);
        }
    }

    @Transactional
    public List<FileResponse> migrateAllToGCS(List<String> fileNames) {
        List<DBFile> files= new ArrayList<>();
        if(fileNames != null && !fileNames.isEmpty()) {
            files = dbFileRepository.findByIsMigratedToGCSFalseOrNullAndNameIn(fileNames);
        } else {
            files = dbFileRepository.findByIsMigratedToGCSFalseOrNull();
        }

        if (files.isEmpty()) {
            logger.info("No files found for migration.");
            return List.of(); // return empty list
        }

        List<DBFile> updatedFiles = new ArrayList<>();
        List<FileResponse> fileResponses = new ArrayList<>();

        for (DBFile file : files) {
            try {
                String fileName = file.getId() + "_" + file.getName();

                BlobInfo blobInfo = BlobInfo.newBuilder(bucketName, fileName)
                        .setContentType(file.getType())
                        .build();
                storage.create(blobInfo, file.getData());

                String signedUrl = getSignedUrl(fileName).toString();
                String publicUrl = String.format("https://storage.googleapis.com/%s/%s", bucketName, fileName);

                file.setIsMigratedToGCS(true);
                file.setGcsFilename(fileName);
                file.setGcsUrl(publicUrl);

                updatedFiles.add(file);
                fileResponses.add(new FileResponse(file.getName(), publicUrl, signedUrl));
            } catch (Exception e) {
                logger.error("Failed to upload file: {}", file.getName(), e);
            }
        }
        try {
            if (!updatedFiles.isEmpty()) {
                dbFileRepository.saveAll(updatedFiles);
                logger.info("Updated {} file records in database.", updatedFiles.size());
            }
        } catch (Exception dbEx) {
            logger.error("Database update failed. Rolling back GCS uploads.", dbEx);
            for (DBFile file : updatedFiles) {
                try {
                    this.delete(file.getGcsFilename());
                } catch (Exception gcsEx) {
                    logger.error("Failed to delete file from GCS: {}", file.getGcsFilename(), gcsEx);
                }
            }
            throw new RuntimeException("Failed to update DB. GCS uploads rolled back.", dbEx);
        }
        return fileResponses;
    }

    public void deleteAll() {
        Page<Blob> blobs = storage.list(bucketName);
        for (Blob blob : blobs.iterateAll()) {
            storage.delete(blob.getBlobId());
        }
    }

    public void publishFileUploadSuccessEvents(List<FileUploadSuccessEvent> createdEvent) {
        Message<List<FileUploadSuccessEvent>> message = MessageBuilder
                .withPayload(createdEvent)
                .setHeader(KafkaHeaders.TOPIC, "file-upload-success-topic")
                .build();
        kafkaTemplate.send(message);
    }

    public void triggerMigration(String fileName) {
        publisherService.publishFileMigrationMessage(fileName);
    }
}
