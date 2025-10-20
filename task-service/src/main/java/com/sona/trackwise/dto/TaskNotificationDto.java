package com.sona.trackwise.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskNotificationDto {
    private Integer taskId;
    private String title;
    private String description;
    private Integer assignedToId;
    private String assignedToName;
    private String status;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;
    private String notificationType;
    private String message;
    private String email;
}
