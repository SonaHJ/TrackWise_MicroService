package com.sona.trackwise.dto;

import com.sona.trackwise.entity.TaskAttachment;
import com.sona.trackwise.entity.TaskPriority;
import com.sona.trackwise.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class TaskRequest {
    private String title;
    private String description;
    private Integer createdUserId;
    private Integer categoryId;
    private String categoryName;
    private Integer subcategoryId;
    private String subcategoryName;
    private TaskPriority priority;
    private TaskStatus status;
    private LocalDate dueDate;
    private LocalDate startDate;
    private Double estimatedHours;
    private Double actualHours;
    private Integer assignedToId;
    private String tags;
    private List<TaskAttachmentRequest> attachmentUrls = new ArrayList<>();
    private Boolean completed;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
