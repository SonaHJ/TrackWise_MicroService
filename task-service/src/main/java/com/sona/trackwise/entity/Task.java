package com.sona.trackwise.entity;

import com.sona.trackwise.dto.TaskAttachmentRequest;
import com.sona.trackwise.dto.TaskRequest;
import com.sona.trackwise.dto.TaskResponse;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Entity
@Table(name = "tasks")
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_user_id", nullable = false)
    private Integer createdUserId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subcategory_id", nullable = false)
    private Subcategory subcategory;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskPriority priority = TaskPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.TODO;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "estimated_hours")
    private Double estimatedHours;

    @Column(name = "actual_hours")
    private Double actualHours;

    @Column(name = "assigned_to")
    private Integer assignedToId;

    @Column
    private String tags;

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TaskAttachment> attachments = new ArrayList<>();

    @Column(nullable = false)
    private Boolean completed = false;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public TaskResponse toResponse() {
        List<TaskAttachmentRequest> attachments = this.attachments.stream()
                .map(attachment -> TaskAttachmentRequest.builder()
                        .fileName(attachment.getFileName())
                        .fileUrl(attachment.getFileUrl())
                        .build())
                .collect(Collectors.toList());

        return TaskResponse.builder()
                .taskId(this.id)
                .title(this.title)
                .description(this.description)
                .createdUserId(this.createdUserId)
                .categoryId(this.category != null ? this.category.getId() : null)
                .categoryName(this.category != null ? this.category.getName() : null)
                .subcategoryId(this.subcategory != null ? this.subcategory.getId() : null)
                .subcategoryName(this.subcategory != null ? this.subcategory.getName() : null)
                .priority(this.priority)
                .status(this.status)
                .dueDate(this.dueDate)
                .attachmentUrls(attachments)
                .startDate(this.startDate)
                .estimatedHours(this.estimatedHours)
                .actualHours(this.actualHours)
                .assignedToId(this.assignedToId)
                .tags(this.tags)
                .completed(this.completed)
                .completedAt(this.completedAt)
                .createdAt(this.createdAt)
                .updatedAt(this.updatedAt)
                .build();
    }

    public static Task fromRequest(TaskRequest request, Integer createdUserId) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setCreatedUserId(createdUserId);
        task.setPriority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM);
        task.setStatus(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO);
        task.setDueDate(request.getDueDate());
        task.setStartDate(request.getStartDate());
        task.setEstimatedHours(request.getEstimatedHours());
        task.setActualHours(request.getActualHours());
        if (request.getAssignedToId() != null && request.getAssignedToId() != 0) {
            task.setAssignedToId(request.getAssignedToId());
        }
        task.setTags(request.getTags());
        task.setCompleted(request.getCompleted() != null ? request.getCompleted() : false);

        // Clear existing attachments if any
        task.getAttachments().clear();

        if (request.getAttachmentUrls() != null) {
            for (TaskAttachmentRequest attachmentRequest : request.getAttachmentUrls()) {
                TaskAttachment attachment = new TaskAttachment();
                attachment.setFileName(attachmentRequest.getFileName());
                attachment.setFileUrl(attachmentRequest.getFileUrl());
                //attachment.setSignedFileUrl(attachmentRequest.getSignedFileUrl());
                attachment.setTask(task);  // set back-reference
                task.getAttachments().add(attachment);
            }
        }
        return task;
    }

    public static List<TaskAttachmentRequest> fromAttachments(List<TaskAttachment> attachments) {
        return attachments.stream()
                .map(attachment -> TaskAttachmentRequest.builder()
                        .fileName(attachment.getFileName())
                        .fileUrl(attachment.getFileUrl())
                        .build())
                .collect(Collectors.toList());
    }
}
