package com.sona.storagesolution.service.pubsub;

import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import com.sona.storagesolution.model.PubSubMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;

@Slf4j
@Service
public class PublisherService {
    private final PubSubTemplate pubSubTemplate;
    private final String topicName;

    public PublisherService(
            PubSubTemplate pubSubTemplate,
            @Value("${spring.cloud.gcp.pubsub.topic.fileMigrationTopic.name}") String topicName) {
        this.pubSubTemplate = pubSubTemplate;
        this.topicName = topicName;
    }

    public String publishMessage(PubSubMessage message) {
        try {
            String messageId = pubSubTemplate.publish(
                    topicName,
                    message.getPayload(),
                    message.getAttributes()
            ).get();

            log.info("Message published to {} with ID: {}", topicName, messageId);
            return messageId;
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            log.error("Error publishing message: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to publish message", e);
        }
    }

    public void publishFileMigrationMessage(String fileName) {
        PubSubMessage message = new PubSubMessage();
        message.setType("FILE_MIGRATION");
        message.setPayload(fileName);
        message.getAttributes().put("action", "MIGRATE");
        message.getAttributes().put("timestamp", String.valueOf(System.currentTimeMillis()));

        publishMessage(message);
    }
}