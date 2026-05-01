package com.devops.multitool.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Model class representing a stored API key.
 */
public class ApiKey {
    private String name;
    private String key;
    private String timestamp;

    public ApiKey() {}

    public ApiKey(String name, String key) {
        this.name = name;
        this.key = key;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    /**
     * Returns a masked version of the key for display purposes.
     */
    public String getMaskedKey() {
        if (key == null || key.length() <= 8) return "••••••••";
        return key.substring(0, 4) + "••••••••" + key.substring(key.length() - 4);
    }

    @Override
    public String toString() {
        return name + " — " + getMaskedKey() + " (" + timestamp + ")";
    }
}
