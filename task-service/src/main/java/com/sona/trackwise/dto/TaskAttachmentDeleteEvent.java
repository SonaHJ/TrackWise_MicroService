package com.sona.trackwise.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskAttachmentDeleteEvent {
    private String fileName;
    private String fileUrl;
    private String signedFileUrl;
}
