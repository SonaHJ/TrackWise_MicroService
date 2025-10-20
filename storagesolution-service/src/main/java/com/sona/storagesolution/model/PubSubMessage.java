package com.sona.storagesolution.model;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class PubSubMessage {
    private String type;  // e.g., "FILE_MIGRATION"
    private String payload;  // e.g., file name or JSON data
    private Map<String, String> attributes = new HashMap<>();
}
