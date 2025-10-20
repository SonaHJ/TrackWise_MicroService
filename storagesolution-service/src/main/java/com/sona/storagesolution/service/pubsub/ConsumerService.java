package com.sona.storagesolution.service.pubsub;

import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import com.sona.storagesolution.service.GoogleCloudStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ConsumerService {
    private final PubSubTemplate pubSubTemplate;
    private final GoogleCloudStorageService storageService;
    private final String subscriptionName;

    public ConsumerService(
            PubSubTemplate pubSubTemplate,
            GoogleCloudStorageService storageService,
            @Value("${spring.cloud.gcp.pubsub.subscription.fileMigrationSub.name}") String subscriptionName) {
        this.pubSubTemplate = pubSubTemplate;
        this.storageService = storageService;
        this.subscriptionName = subscriptionName;
    }

    @PostConstruct
    public void subscribe() {
        log.info("Subscribing to subscription: {}", subscriptionName);
        pubSubTemplate.subscribe(subscriptionName, this::processMessage);
    }

    private void processMessage(BasicAcknowledgeablePubsubMessage message) {
        try {
            String payload = message.getPubsubMessage().getData().toStringUtf8();
            Map<String, String> attributes = message.getPubsubMessage().getAttributesMap();

            log.info("Received message: {} with attributes: {}", payload, attributes);

            String messageType = attributes.get("type");
            if ("FILE_MIGRATION".equals(messageType)) {
                storageService.migrateAllToGCS(List.of(payload));
            }

            message.ack();
        } catch (Exception e) {
            log.error("Error processing message: {}", e.getMessage(), e);
            message.nack(); // Negative acknowledgement - message will be redelivered
        }
    }
}