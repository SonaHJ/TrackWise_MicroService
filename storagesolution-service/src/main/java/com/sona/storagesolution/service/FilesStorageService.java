package com.sona.storagesolution.service;

import java.io.IOException;
import java.util.List;

import com.sona.storagesolution.model.FileResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FilesStorageService {

    public FileResponse save(MultipartFile file) throws IOException;

    public Resource load(String filename);

    public boolean delete(String filename);

    public void deleteAll();

    public List<FileResponse> loadAll();
}