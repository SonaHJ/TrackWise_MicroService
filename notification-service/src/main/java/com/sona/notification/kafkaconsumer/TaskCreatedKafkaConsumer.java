package com.sona.notification.kafkaconsumer;

import com.sona.notification.client.UserServiceClient;
import com.sona.trackwise.dto.TaskResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class TaskCreatedKafkaConsumer {

    private final JavaMailSender javaMailSender;
    private final UserServiceClient userServiceClient;

    @Value("${spring.mail.username}")
    private String fromMailId;

    @KafkaListener(topics = {"task-topic", "test"}, groupId = "my-consumer-group")
    public void listen(TaskResponse task) {
        log.info("Processing task: {}", task.getTaskId());

        try {
            List<Long> userIds = new ArrayList<>();
            userIds.add(task.getCreatedUserId().longValue());
            Long assigneeId = null;
            if (task.getAssignedToId() != null) {
                assigneeId = task.getAssignedToId().longValue();
                userIds.add(assigneeId);
            }

            // Fetch user details
            Map<Long, UserServiceClient.UserResponse> users = userServiceClient.getUsersByIds(userIds);

            // Get creator details
            Long creatorId = task.getCreatedUserId().longValue();
            UserServiceClient.UserResponse creator = users.get(creatorId);

            // Get assignee details if assignee exists
            UserServiceClient.UserResponse assignee = assigneeId != null ? users.get(assigneeId) : null;

            // Log found users
            log.info("Found users - Creator: {}, Assignee: {}",
                    creator != null ? creator.email() : "null",
                    assignee != null ? assignee.email() : "null");

            sendTaskNotification(creator, task, "Task Created",
                        String.format("You have created a new task: %s", task.getTitle()));

            if (assignee != null) {
                sendTaskNotification(assignee, task, "New Task Assigned",
                        String.format("A new task has been assigned to you: %s", task.getTitle()));
            } else {
                log.warn("Skipping notification - Assignee not found for task: {}", task.getTaskId());
            }
        } catch (Exception e) {
            log.error("Error processing task notification: {}", e.getMessage(), e);
        }
    }

    private void sendTaskNotification(UserServiceClient.UserResponse recipient,
                                      TaskResponse task,
                                      String subjectPrefix,
                                      String messageBody) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(fromMailId);
            mailMessage.setTo(recipient.email());
            mailMessage.setSubject(String.format("%s: %s", subjectPrefix, task.getTitle()));
            mailMessage.setText(String.format(
                    "Hello %s,\n\n" +
                            "%s\n" +
                            "Description: %s\n" +
                            "Due Date: %s\n\n" +
                            "Thank you!",
                    recipient.username(),
                    messageBody,
                    task.getDescription(),
                    task.getDueDate() != null ? task.getDueDate().toString() : "No due date"
            ));

            javaMailSender.send(mailMessage);
            log.info("Notification email sent to {}", recipient.email());
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", recipient.email(), e.getMessage());
        }
    }
}