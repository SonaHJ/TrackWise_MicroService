package com.sona.notification.kafkaconsumer;

import com.sona.storagesolution.model.FileUploadSuccessEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@Service
public class FileUploadSuccessConsumer {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String fromMailId;

    @Value("${notification.recipient.email:admin@example.com}")
    private String defaultRecipientEmail;

    @KafkaListener(topics = {"file-upload-success-topic", "test"}, groupId = "my-consumer-group")
    public void listen(List<Map<String, Object>> successEvents) {
        if (successEvents == null || successEvents.isEmpty()) {
            log.warn("Received empty or null list of file upload events");
            return;
        }

        List<FileUploadSuccessEvent> events = successEvents.stream()
                .map(map -> new FileUploadSuccessEvent(
                        (String) map.get("fileName"),
                        (String) map.get("filePath"),
                        (String) map.get("fileUrl")
                ))
                .toList();
        sendFileUploadNotification(events);

        log.info("Processing {} file upload success events", events.size());

        try {
            sendFileUploadNotification(events);
            log.info("File upload notifications sent for {} files", events.size());
        } catch (Exception e) {
            log.error("Failed to send file upload notifications: {}", e.getMessage(), e);
        }
    }

    private void sendFileUploadNotification(List<FileUploadSuccessEvent> events) {
        if (events == null || events.isEmpty()) {
            log.warn("No file upload events to process");
            return;
        }

        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(fromMailId);
            mailMessage.setTo(fromMailId);

            if (events.size() == 1) {
                FileUploadSuccessEvent event = events.get(0);
                mailMessage.setSubject("File Uploaded Successfully to GCS");
                String message = String.format(
                    "Hello User,\n\n" +
                    "A new file has been successfully uploaded to the GCS.\n\n" +
                    "File Details:\n" +
                    "- File Name: %s\n" +
                    "- File Path: %s\n" +
                    "- Access URL: %s\n\n" +
                    "Thank you for using our service!",
                    event.getFileName(),
                    event.getFilePath(),
                    event.getFileUrl()
                );
                mailMessage.setText(message);
            } else {
                mailMessage.setSubject(String.format("%d Files Uploaded Successfully to GCS", events.size()));

                StringBuilder message = new StringBuilder();
                message.append("Hello User,\n\n");
                message.append(String.format("The following %d files have been successfully uploaded to the GCS.\n\n", events.size()));
                message.append("Uploaded Files:\n");

                for (FileUploadSuccessEvent event : events) {
                    message.append(String.format(
                        "- %s (Path: %s, URL: %s)\n",
                        event.getFileName(),
                        event.getFilePath(),
                        event.getFileUrl()
                    ));
                }

                message.append("\nThank you for using our service!");
                mailMessage.setText(message.toString());
            }

            javaMailSender.send(mailMessage);
            log.info("Sent email notification for {} uploaded files to {}", events.size(), fromMailId);
        } catch (Exception e) {
            log.error("Failed to send file upload notifications: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send notification email", e);
        }
    }
}
