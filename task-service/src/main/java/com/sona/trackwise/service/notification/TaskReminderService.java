package com.sona.trackwise.service.notification;

import com.sona.trackwise.repository.TaskRepository;
import com.sona.trackwise.dto.TaskNotificationDto;
import com.sona.trackwise.entity.Task;
import com.sona.trackwise.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskReminderService {
    private final TaskRepository taskRepository;
    private final KafkaNotification kafkaNotification;

    @Async
    @Transactional(readOnly = true)
    public void processDueTasks() {
        log.info("Starting async task reminder processing on thread: {}", Thread.currentThread().getName());

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate nextWeek = today.plusDays(7);

        kafkaNotification.sendNotifications(taskRepository.findByDueDateAndCompleted(today, false),
                "DUE_TODAY", "is due today!");

        kafkaNotification.sendNotifications(taskRepository.findByDueDateAndCompleted(tomorrow, false),
                "DUE_SOON", "is due tomorrow!");

        kafkaNotification.sendNotifications(taskRepository.findByDueDateBetweenAndCompleted(
                        tomorrow.plusDays(1), nextWeek, false),
                "DUE_SOON", "is due soon!");

        kafkaNotification.sendNotifications(taskRepository.findByDueDateBeforeAndCompleted(today, false),
                "OVERDUE", "is overdue!");

        log.info("Finished async task reminder processing.");
    }


}
