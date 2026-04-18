package com.example.guestfingerprint.model;

import java.util.Map;

public class GuestEvent {
    private String eventType;
    private String pageUrl;
    private String timestamp;
    private Map<String, Object> metadata;

    public GuestEvent() {
    }

    public GuestEvent(String eventType, String pageUrl, String timestamp, Map<String, Object> metadata) {
        this.eventType = eventType;
        this.pageUrl = pageUrl;
        this.timestamp = timestamp;
        this.metadata = metadata;
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getPageUrl() { return pageUrl; }
    public void setPageUrl(String pageUrl) { this.pageUrl = pageUrl; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
}
