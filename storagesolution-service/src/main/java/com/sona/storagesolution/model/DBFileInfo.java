package com.sona.storagesolution.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
public class DBFileInfo {
    private Long fileId;
    private String filename;
    private String downloadUrl;
    private String errorMessage;
}