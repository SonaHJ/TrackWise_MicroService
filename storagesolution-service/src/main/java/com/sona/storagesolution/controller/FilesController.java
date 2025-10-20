package com.sona.storagesolution.controller;

import java.util.ArrayList;
import java.util.List;

import com.sona.storagesolution.exception.ResponseMessage;
import com.sona.storagesolution.model.FileResponse;
import com.sona.storagesolution.model.FileUploadSuccessEvent;
import com.sona.storagesolution.service.GoogleCloudStorageService;
import com.sona.storagesolution.service.LocalStorageService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequiredArgsConstructor
public class FilesController {
    private static final Logger logger = LoggerFactory.getLogger(FilesController.class);

    private final LocalStorageService localStorageService;
    private final GoogleCloudStorageService googleCloudStorageService;

    @PostMapping("/upload")
    public ResponseEntity<List<FileResponse>> uploadFiles(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(name = "isGoogleStorage", defaultValue = "false") boolean isGoogleStorage) {

        List<FileResponse> responses = new ArrayList<>();
        List<FileUploadSuccessEvent> fileUploadSuccessEvents = new ArrayList<>();

        for (MultipartFile file : files) {
            String originalFilename = file.getOriginalFilename();
            logger.info("Received request to upload file: {} ({} bytes), storage type: {}",
                    originalFilename, file.getSize(), isGoogleStorage ? "Google Cloud Storage" : "Local Storage");

            try {
                FileResponse fileUpload;
                if (isGoogleStorage) {
                    logger.debug("Uploading to Google Cloud Storage");
                    fileUpload = googleCloudStorageService.save(file);
                } else {
                    logger.debug("Uploading to local storage");
                    fileUpload = localStorageService.save(file);
                }
                logger.info("Successfully uploaded file: {}", originalFilename);
                responses.add(fileUpload);
                fileUploadSuccessEvents.add(new FileUploadSuccessEvent
                        (fileUpload.fileName(),
                                fileUpload.fileUrl(),
                                fileUpload.signedFileUrl()));

            } catch (Exception e) {
                String errorMsg = String.format("Failed to upload file: %s. Error: %s",
                        originalFilename, e.getMessage());
                logger.error(errorMsg, e);
                throw new RuntimeException(errorMsg, e);
            }
        }
        googleCloudStorageService.publishFileUploadSuccessEvents(fileUploadSuccessEvents);
        return ResponseEntity.status(HttpStatus.OK).body(responses);
    }


    @GetMapping("/files")
    public ResponseEntity<List<FileResponse>> getListFiles(
            @RequestParam(name = "isGoogleStorage", defaultValue = "false") boolean isGoogleStorage) {
        logger.info("Fetching list of all files from {}",
                isGoogleStorage ? "Google Cloud Storage" : "Local Storage");
        List<FileResponse> fileInfos;
        try {
            if(isGoogleStorage) {
                fileInfos = googleCloudStorageService.loadAll();
            } else {
                fileInfos = localStorageService.loadAll();
            }
            logger.info("Successfully retrieved {} files", fileInfos.size());
            return ResponseEntity.status(HttpStatus.OK).body(fileInfos);
        } catch (Exception e) {
            logger.error("Failed to retrieve file list: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/files/{filename:.+}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename,
                                            @RequestParam(name = "isGoogleStorage", defaultValue = "false") boolean isGoogleStorage) {
        logger.info("Request to download file: {} from {}",
                filename, isGoogleStorage ? "Google Cloud Storage" : "Local Storage");

        try {
            Resource file;
            if(isGoogleStorage) {
                file = googleCloudStorageService.load(filename);
            } else {
                file = localStorageService.load(filename);
            }

            logger.debug("File found: {}", file.getFilename());
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                           "attachment; filename=\"" + file.getFilename() + "\"")
                    .body(file);
        } catch (Exception e) {
            logger.error("Error retrieving file {}: {}", filename, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/files/{filename:.+}")
    public ResponseEntity<ResponseMessage> deleteFile(@PathVariable String filename,
                                                      @RequestParam(name = "isGoogleStorage", defaultValue = "false") boolean isGoogleStorage) {
        logger.info("Request to delete file {} from {}",
                filename, isGoogleStorage ? "Google Cloud Storage" : "Local Storage");
        try {
            boolean existed;
            if(isGoogleStorage) {
                existed = googleCloudStorageService.delete(filename);
            } else {
                existed = localStorageService.delete(filename);
            }
            if (existed) {
                String message = String.format("Successfully deleted file: %s", filename);
                logger.info(message);
                return ResponseEntity.ok(new ResponseMessage(message));
            }

            String notFoundMsg = String.format("File not found: %s", filename);
            logger.warn(notFoundMsg);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ResponseMessage(notFoundMsg));

        } catch (Exception e) {
            String errorMsg = String.format("Failed to delete file: %s. Error: %s",
                filename, e.getMessage());
            logger.error(errorMsg, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseMessage(errorMsg));
        }
    }

    @DeleteMapping("/files")
    public ResponseEntity<ResponseMessage> deleteAllFiles(@RequestParam("isGoogleStorage") boolean isGoogleStorage) {
        logger.info("Request to delete all files in {}",
                isGoogleStorage ? "Google Cloud Storage" : "Local Storage");
        try {
            if (isGoogleStorage) {
                googleCloudStorageService.deleteAll();
            } else {
                localStorageService.deleteAll();
            }

            String message = String.format("All files deleted from %s", isGoogleStorage ? "Google Cloud Storage" : "Local Storage");
            logger.info(message);
            return ResponseEntity.ok(new ResponseMessage(message));

        } catch (Exception e) {
            String errorMsg = "Failed to delete all files: " + e.getMessage();
            logger.error(errorMsg, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseMessage(errorMsg));
        }
    }

    @PostMapping("/migrateall")
    public ResponseEntity<List<FileResponse>> migrate(@RequestBody List<String> fileNames) {
        List<FileResponse> fileResponses = googleCloudStorageService.migrateAllToGCS(fileNames);
        return ResponseEntity.ok(fileResponses);
    }
}