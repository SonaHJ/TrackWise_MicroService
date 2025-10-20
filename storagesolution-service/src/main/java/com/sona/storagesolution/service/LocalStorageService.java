package com.sona.storagesolution.service;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.sona.storagesolution.controller.FilesController;
import com.sona.storagesolution.model.FileResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;

@Service
public class LocalStorageService implements FilesStorageService {

    private final Path root = Paths.get("uploads");

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize folder for upload!");
        }
    }

    @Override
    public FileResponse save(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            originalFilename = "unnamed_" + System.currentTimeMillis();
        }
        
        try {
            Path targetPath = this.root.resolve(originalFilename);
            Files.copy(file.getInputStream(), targetPath);

            String fileUrl = MvcUriComponentsBuilder
                    .fromMethodName(FilesController.class, "getFile", originalFilename, false) // or true for Google Storage
                    .build()
                    .toString();
            return new FileResponse(originalFilename,fileUrl,"");
        } catch (Exception e) {
            if (e instanceof FileAlreadyExistsException) {
                throw new RuntimeException("A file of that name already exists.");
            }
            throw new RuntimeException("Failed to save file: " + e.getMessage(), e);
        }
    }

    @Override
    public Resource load(String filename) {
        try {
            Path file = root.resolve(filename);
            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Could not read the file!");
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }

    @Override
    public boolean delete(String filename) {
        try {
            Path file = root.resolve(filename);
            return Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }

    @Override
    public void deleteAll() {
        FileSystemUtils.deleteRecursively(root.toFile());
    }

    @Override
    public List<FileResponse> loadAll() {
        try (Stream<Path> paths = Files.walk(this.root, 1)) {
            return paths
                    .filter(path -> !path.equals(this.root))
                    .map(this.root::relativize)
                    .map(path -> {
                        String storedFilename = path.getFileName().toString();
                        String originalFilename = storedFilename;
                        
                        // If using UUID prefix like in GCS, extract original filename
                        if (storedFilename.contains("_")) {
                            originalFilename = storedFilename.substring(storedFilename.indexOf("_") + 1);
                        }
                        
                        String fileUrl = MvcUriComponentsBuilder
                                .fromMethodName(FilesController.class, "getFile", storedFilename)
                                .build()
                                .toString();
                                
                        return new FileResponse(originalFilename, storedFilename, fileUrl);
                    })
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Could not load the files: " + e.getMessage(), e);
        }
    }
}