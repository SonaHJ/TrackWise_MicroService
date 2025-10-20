package com.sona.trackwise.service.notification;

import com.sona.trackwise.dto.TaskNotificationDto;
import com.sona.trackwise.entity.Task;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaNotification {

    private final KafkaTemplate<String, TaskNotificationDto> kafkaTemplate;
    private static final String TASK_NOTIFICATION_TOPIC = "task-notification-topic";

    public void sendNotifications(List<Task> tasks, String notificationType, String messageSuffix) {
        tasks.parallelStream().forEach(task -> {
            TaskNotificationDto notification = TaskNotificationDto.builder()
                    .taskId(task.getId())
                    .title(task.getTitle())
                    .description(task.getDescription())
                    .assignedToId(task.getAssignedToId())
                    .status(task.getStatus().name())
                    .dueDate(task.getDueDate())
                    .notificationType(notificationType)
                    .message(String.format("Task '%s' %s", task.getTitle(), messageSuffix))
                    .build();

            kafkaTemplate.send(TASK_NOTIFICATION_TOPIC, notification);
            log.info("Sent [{}] notification for task ID: {}", notificationType, task.getId());
        });
    }
}
