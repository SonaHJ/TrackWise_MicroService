package com.sona.storagesolution.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadSuccessEvent {
    private String fileName;
    private String filePath;
    private String fileUrl;
    //private String uploadedBy;
}
