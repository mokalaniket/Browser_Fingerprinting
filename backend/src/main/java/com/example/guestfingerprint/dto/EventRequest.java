package com.example.guestfingerprint.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public class EventRequest {
    @NotBlank
    private String fingerprintId;
    @NotBlank
    private String eventType;
    @NotBlank
    private String pageUrl;
    private String timestamp;
    private Map<String, Object> metadata;
    private String userId;

    public String getFingerprintId() { return fingerprintId; }
    public void setFingerprintId(String fingerprintId) { this.fingerprintId = fingerprintId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getPageUrl() { return pageUrl; }
    public void setPageUrl(String pageUrl) { this.pageUrl = pageUrl; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
