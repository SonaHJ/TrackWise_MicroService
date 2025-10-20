package com.sona.storagesolution.controller;

import com.sona.storagesolution.entity.DBFile;
import com.sona.storagesolution.exception.ResponseMessage;
import com.sona.storagesolution.model.DBFileInfo;
import com.sona.storagesolution.model.FileResponse;
import com.sona.storagesolution.service.DatabaseStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/db")
@CrossOrigin(origins = "http://localhost:4200") // Adjust for frontend if needed
public class DBFileController {

    @Autowired
    private DatabaseStorageService databaseStorageService;

    @PostMapping("/upload")
    public ResponseEntity<List<DBFileInfo>> uploadToDb(@RequestParam("files") List<MultipartFile> files) {
        List<DBFileInfo> responses = new ArrayList<>();
        for (MultipartFile file : files) {
            try {
                DBFileInfo response = databaseStorageService.save(file);
                responses.add(response);
            } catch (Exception e) {
                String errorMessage = "Failed to upload file: " + file.getOriginalFilename() + ". Error: " + e.getMessage();
                responses.add(new DBFileInfo(0L, file.getOriginalFilename(), null, errorMessage));
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(responses);
            }
        }
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/files")
    public ResponseEntity<List<FileResponse>> getDbFiles() {
        List<FileResponse> files = databaseStorageService.loadAll();
        return ResponseEntity.ok(files);
    }

    @GetMapping("/files/{id}")
    public ResponseEntity<Resource> getDbFile(@PathVariable Long id) {
        try {
            Resource file = databaseStorageService.load(id);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"file_" + id + "\"")
                    .body(file);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) {
        DBFile file = databaseStorageService.load1(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                .contentType(MediaType.parseMediaType(file.getType()))
                .body(file.getData());
    }

    @DeleteMapping("/files/{id}")
    public ResponseEntity<ResponseMessage> deleteDbFile(@PathVariable Long id) {
        boolean deleted = databaseStorageService.delete(id);
        if (deleted) {
            return ResponseEntity.ok(new ResponseMessage("Deleted file with id " + id));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ResponseMessage("File not found with id " + id));
    }

    @DeleteMapping("/files")
    public ResponseEntity<ResponseMessage> deleteAllDbFiles() {
        databaseStorageService.deleteAll();
        return ResponseEntity.ok(new ResponseMessage("All DB files deleted"));
    }

    @GetMapping("/files/{fileName}")
    public ResponseEntity<List<FileResponse>> getFilesByName(@PathVariable String fileName) {
        List<DBFile> files = databaseStorageService.findAllByName(fileName);

        if (files.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<FileResponse> responses = files.stream()
                .map(f -> new FileResponse(f.getName(), "/db/files/" + f.getId(), null))
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }


}
