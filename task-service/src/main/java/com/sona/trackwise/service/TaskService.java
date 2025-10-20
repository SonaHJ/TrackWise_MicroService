package com.sona.trackwise.service;

import com.sona.trackwise.dto.TaskAttachmentDeleteEvent;
import com.sona.trackwise.dto.TaskAttachmentRequest;
import com.sona.trackwise.dto.TaskRequest;
import com.sona.trackwise.dto.TaskResponse;
import com.sona.trackwise.entity.*;
import com.sona.trackwise.mapper.TaskMapper;
import com.sona.trackwise.repository.CategoryRepository;
import com.sona.trackwise.repository.SubcategoryRepository;
import com.sona.trackwise.repository.TaskRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTemplate<String, List<TaskAttachmentRequest>> kafkaTemplateAttachmentDelete;

    public Page<TaskResponse> getAllTasks(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return taskRepository.findAll(pageable)
                .map(Task::toResponse);
    }

    public List<TaskResponse> getAllTasksByCreatedUserId(Integer createdUserId) {
        return taskRepository.findByCreatedUserId(createdUserId).stream()
                .map(Task::toResponse)
                .collect(Collectors.toList());
    }

    public List<TaskResponse> getTasksByCategory(Integer categoryId) {
        return taskRepository.findByCategoryId(categoryId).stream()
                .map(Task::toResponse)
                .collect(Collectors.toList());
    }

    public List<TaskResponse> getTasksBySubcategory(Integer subcategoryId) {
        return taskRepository.findBySubcategoryId(subcategoryId).stream()
                .map(Task::toResponse)
                .collect(Collectors.toList());
    }

    public List<TaskResponse> getTasksByCategoryAndSubcategory(Integer categoryId, Integer subcategoryId) {
        return taskRepository.findByCategoryIdAndSubcategoryId(categoryId, subcategoryId).stream()
                .map(Task::toResponse)
                .collect(Collectors.toList());
    }

    public List<TaskResponse> getTasksByCategoryAndSubcategories(Integer categoryId, List<Integer> subcategoryIds) {
        if (subcategoryIds == null || subcategoryIds.isEmpty()) {
            return getTasksByCategory(categoryId);
        }
        return taskRepository.findByCategoryIdAndSubcategoryIdIn(categoryId, subcategoryIds).stream()
                .map(Task::toResponse)
                .collect(Collectors.toList());
    }

    public Page<TaskResponse> getTasksByFilters(Integer categoryId, List<Integer> subcategoryIds, List<TaskStatus> statuses, String title, int page, int size) {
        // Handle empty lists - convert to null for query
        List<Integer> subcategoryIdsToUse = (subcategoryIds != null && subcategoryIds.isEmpty()) ? null : subcategoryIds;
        List<TaskStatus> statusesToUse = (statuses != null && statuses.isEmpty()) ? null : statuses;
        // Handle empty string - convert to null for query
        String titleToUse = (title != null && title.trim().isEmpty()) ? null : title;
        
        Pageable pageable = PageRequest.of(page, size);
        return taskRepository.findTasksByFilters(categoryId, subcategoryIdsToUse, statusesToUse, titleToUse, pageable)
                .map(Task::toResponse);
    }

    public TaskResponse getTaskByIdAndUserId(Integer id, Integer createdUserId) {
        return taskRepository.findById(id)
                .filter(task -> task.getCreatedUserId().equals(createdUserId))
                .map(Task::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Task not found with id: " + id));
    }
    
    public TaskResponse getTaskById(Integer id) {
        return taskRepository.findById(id)
                .map(Task::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Task not found with id: " + id));
    }

    @Transactional
    public TaskResponse createTask(TaskRequest taskRequest, Integer userId) {
        // Fetch category and subcategory
        Category category = categoryRepository.findById(taskRequest.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + taskRequest.getCategoryId()));

        Subcategory subcategory = subcategoryRepository.findById(taskRequest.getSubcategoryId())
                .orElseThrow(() -> new EntityNotFoundException("Subcategory not found with id: " + taskRequest.getSubcategoryId()));

        // Validate that subcategory belongs to the selected category
        if (!subcategory.getCategory().getId().equals(category.getId())) {
            throw new IllegalArgumentException("Subcategory does not belong to the selected category");
        }

        Task task = Task.fromRequest(taskRequest, userId);
        task.setCategory(category);
        task.setSubcategory(subcategory);
        TaskResponse taskResponse = taskRepository.save(task).toResponse();
        this.sendToKafka(taskResponse);
        return taskResponse;
    }

    @Transactional
    public TaskResponse updateTask(Integer id, TaskRequest taskRequest, Integer createdUserId) {
        return taskRepository.findById(id)
                .map(task -> {
                    if (!task.getCreatedUserId().equals(createdUserId)) {
                        throw new EntityNotFoundException("Task not found with id: " + id);
                    }

                    // Update category and subcategory if provided
                    if (taskRequest.getCategoryId() != null) {
                        Category category = categoryRepository.findById(taskRequest.getCategoryId())
                                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + taskRequest.getCategoryId()));
                        task.setCategory(category);
                    }

                    if (taskRequest.getSubcategoryId() != null) {
                        Subcategory subcategory = subcategoryRepository.findById(taskRequest.getSubcategoryId())
                                .orElseThrow(() -> new EntityNotFoundException("Subcategory not found with id: " + taskRequest.getSubcategoryId()));

                        // Validate that subcategory belongs to the selected category
                        if (!subcategory.getCategory().getId().equals(task.getCategory().getId())) {
                            throw new IllegalArgumentException("Subcategory does not belong to the selected category");
                        }
                        task.setSubcategory(subcategory);
                    }

                    task.setTitle(taskRequest.getTitle());
                    task.setDescription(taskRequest.getDescription());
                    task.setStartDate(taskRequest.getStartDate());
                    task.setEstimatedHours(taskRequest.getEstimatedHours());
                    task.setActualHours(taskRequest.getActualHours());
                    task.setAssignedToId(taskRequest.getAssignedToId());
                    task.setTags(taskRequest.getTags());

                    if (taskRequest.getPriority() != null) {
                        task.setPriority(taskRequest.getPriority());
                    }
                    
                    if (taskRequest.getStatus() != null) {
                        task.setStatus(taskRequest.getStatus());
                    }

                    task.setDueDate(taskRequest.getDueDate());
                    
                    // Handle attachments
                    if (taskRequest.getAttachmentUrls() != null) {
                        // Get existing file URLs for comparison
                        Set<String> existingFileUrls = task.getAttachments().stream()
                                .map(TaskAttachment::getFileUrl)
                                .collect(Collectors.toSet());

                        // Remove attachments that are not in the new request
                        task.getAttachments().removeIf(
                                attachment -> taskRequest.getAttachmentUrls().stream()
                                        .noneMatch(req -> req.getFileUrl().equals(attachment.getFileUrl()))
                        );

                        // Add or update attachments from the request
                        for (TaskAttachmentRequest attachmentRequest : taskRequest.getAttachmentUrls()) {
                            // Check if this attachment already exists
                            boolean attachmentExists = task.getAttachments().stream()
                                    .anyMatch(att -> att.getFileUrl().equals(attachmentRequest.getFileUrl()));

                            if (!attachmentExists) {
                                TaskAttachment attachment = new TaskAttachment();
                                attachment.setFileName(attachmentRequest.getFileName());
                                attachment.setFileUrl(attachmentRequest.getFileUrl());
                                attachment.setTask(task);
                                task.getAttachments().add(attachment);
                            } else {
                                // Update existing attachment
                                TaskAttachment existingAttachment = task.getAttachments().stream()
                                        .filter(att -> att.getFileUrl().equals(attachmentRequest.getFileUrl()))
                                        .findFirst()
                                        .orElseThrow(() -> new EntityNotFoundException("Attachment not found with file URL: " + attachmentRequest.getFileUrl()));

                                existingAttachment.setFileName(attachmentRequest.getFileName());
                            }
                        }
                    }
                    
                    // Handle completion status
                    if (taskRequest.getCompleted() != null) {
                        task.setCompleted(taskRequest.getCompleted());
                        if (taskRequest.getCompleted() && task.getCompletedAt() == null) {
                            task.setCompletedAt(java.time.LocalDateTime.now());
                        } else if (!taskRequest.getCompleted()) {
                            task.setCompletedAt(null);
                        }
                    }
                    
                    return taskRepository.save(task).toResponse();
                })
                .orElseThrow(() -> new EntityNotFoundException("Task not found with id: " + id));
    }

    public void deleteTask(Integer id, Integer createdUserId) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task not found with id: " + id));
        
        if (!task.getCreatedUserId().equals(createdUserId)) {
            throw new EntityNotFoundException("Task not found with id: " + id);
        }
        
        taskRepository.delete(task);
        if(task.getAttachments() != null) {
            sendToKafkaAttachmentDeleteEvent(Task.fromAttachments(task.getAttachments() ));
        }
    }

    private void sendToKafka(TaskResponse taskResponse) {
        Message<TaskResponse> message = MessageBuilder
                .withPayload(taskResponse)
                .setHeader(KafkaHeaders.TOPIC, "task-topic")
                .build();
        kafkaTemplate.send(message);
    }

    private void sendToKafkaAttachmentDeleteEvent(List<TaskAttachmentRequest> attachments) {
        Message<List<TaskAttachmentRequest>> message = MessageBuilder
                .withPayload(attachments)
                .setHeader(KafkaHeaders.TOPIC, "file-delete-topic")
                .build();
        kafkaTemplateAttachmentDelete.send(message);
    }
}
