package com.sona.trackwise.service.notification;

import com.sona.trackwise.dto.TaskNotificationDto;
import com.sona.trackwise.entity.Task;
import com.sona.trackwise.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskNotificationService {

    private final TaskRepository taskRepository;
    private final KafkaTemplate<String, TaskNotificationDto> kafkaTemplate;
    private static final String TASK_NOTIFICATION_TOPIC = "task-notification-topic";

    @Scheduled(cron = "0 0 9 * * ?") // Runs every day at 9 AM
    @Transactional(readOnly = true)
    public void checkDueTasks() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate nextWeek = today.plusDays(7);

        // Get tasks due today
        List<Task> dueTodayTasks = taskRepository.findByDueDateAndCompleted(today, false);
        sendNotifications(dueTodayTasks, "DUE_TODAY", "is due today!");

        // Get tasks due tomorrow
        List<Task> dueTomorrowTasks = taskRepository.findByDueDateAndCompleted(tomorrow, false);
        sendNotifications(dueTomorrowTasks, "DUE_SOON", "is due tomorrow!");

        // Get tasks due within a week
        List<Task> dueNextWeekTasks = taskRepository.findByDueDateBetweenAndCompleted(
                tomorrow.plusDays(1), nextWeek, false);
        sendNotifications(dueNextWeekTasks, "DUE_SOON", "is due soon!");

        // Get overdue tasks
        List<Task> overdueTasks = taskRepository.findByDueDateBeforeAndCompleted(today, false);
        sendNotifications(overdueTasks, "OVERDUE", "Is overdue!");
    }

    private void sendNotifications(List<Task> tasks, String notificationType, String messageSuffix) {
        tasks.forEach(task -> {
            TaskNotificationDto notification = TaskNotificationDto.builder()
                    .taskId(task.getId())
                    .title(task.getTitle())
                    .description(task.getDescription())
                    .assignedToId(task.getAssignedToId())
                    .status(task.getStatus().name())
                    .dueDate(task.getDueDate())
                    .notificationType(notificationType)
                    .message(String.format("Task '%s' %s", task.getTitle(), messageSuffix))
                    // Add more user details if available (e.g., email, name)
                    .build();

            kafkaTemplate.send(TASK_NOTIFICATION_TOPIC, notification);
            log.info("Sent {} notification for task ID: {}", notificationType, task.getId());
        });
    }
}
