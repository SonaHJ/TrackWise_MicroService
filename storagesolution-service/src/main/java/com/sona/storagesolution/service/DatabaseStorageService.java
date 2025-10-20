package com.sona.storagesolution.service;

import com.sona.storagesolution.entity.DBFile;
import com.sona.storagesolution.model.DBFileInfo;
import com.sona.storagesolution.model.FileResponse;
import com.sona.storagesolution.repository.DBFileRepository;
import jakarta.servlet.ServletContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DatabaseStorageService {

    @Autowired
    private DBFileRepository fileRepository;


        @Autowired
        private DBFileRepository dbFileRepository;

        @Autowired
        private ServletContext servletContext;  // optional, for building URLs

        public DBFileInfo save(MultipartFile file) throws IOException {
            String fileName = StringUtils.cleanPath(file.getOriginalFilename());
            DBFile dbFile = new DBFile(fileName, file.getContentType(), file.getBytes());
            DBFile savedFile = dbFileRepository.save(dbFile);

            // Build download URL assuming you have a /files/download/{id} endpoint
            String downloadUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/db/download/")
                    .path(savedFile.getId().toString())
                    .toUriString();

            return new DBFileInfo(savedFile.getId(), savedFile.getName(), downloadUrl,"");
        }

    public List<FileResponse> loadAll() {
        return fileRepository.findAll()
                .stream()
                .map(f -> {
                    String fileUrl = "/db/files/" + f.getId();
                    //String signedFileUrl = generateSignedUrl(f.getId());
                    return new FileResponse(f.getName(), fileUrl, "signedFileUrl");
                })
                .collect(Collectors.toList());
    }


    public Resource load(Long id) {
        DBFile file = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found with id " + id));
        return new ByteArrayResource(file.getData());
    }

    public DBFile load1(Long id) {
        return fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found with id " + id));
    }

    public boolean delete(Long id) {
        if (fileRepository.existsById(id)) {
            fileRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public void deleteAll() {
        fileRepository.deleteAll();
    }

    public List<DBFile> findAllByName(String fileName) {
        return fileRepository.findAllByName(fileName);
    }
}

