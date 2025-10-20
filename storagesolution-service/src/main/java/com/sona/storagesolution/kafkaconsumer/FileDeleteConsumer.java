package com.sona.storagesolution.kafkaconsumer;

import com.sona.storagesolution.model.FileUploadSuccessEvent;
import com.sona.storagesolution.service.GoogleCloudStorageService;
import com.sona.storagesolution.service.LocalStorageService;
import com.sona.trackwise.dto.TaskAttachmentRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@Service
public class FileDeleteConsumer {

    private final GoogleCloudStorageService googleCloudStorageService;
    private final LocalStorageService localStorageService;

    @KafkaListener(topics = {"file-delete-topic"}, groupId = "my-consumer-group")
    public void listen(List<Map<String, Object>> deleteEvent) {
        log.info("Processing {} file delete events", deleteEvent.size());
        if (deleteEvent == null || deleteEvent.isEmpty()) {
            log.warn("Received empty or null list of file upload events");
            return;
        }

        List<TaskAttachmentRequest> events = deleteEvent.stream()
                .map(map -> new TaskAttachmentRequest(
                        (String) map.get("fileName"),
                        (String) map.get("fileUrl"),
                        (String) map.get("signedFileUrl")
                ))
                .toList();
        events.forEach(event -> {
            if(event.getFileName() != null) {
                if(localStorageService.delete(event.getFileName())) {
                    log.info("Successfully deleted file: {} from local storage", event.getFileName());
                } else {
                    googleCloudStorageService.delete(event.getFileName());
                    log.info("Successfully deleted file: {} from Google cloud storage", event.getFileName());
                }
            }
        });
    }
}
