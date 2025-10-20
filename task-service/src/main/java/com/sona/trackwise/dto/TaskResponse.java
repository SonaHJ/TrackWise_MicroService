package com.sona.trackwise.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sona.trackwise.entity.TaskPriority;
import com.sona.trackwise.entity.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    private Integer taskId;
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
    private List<TaskAttachmentRequest> attachmentUrls;
    private Boolean completed;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
