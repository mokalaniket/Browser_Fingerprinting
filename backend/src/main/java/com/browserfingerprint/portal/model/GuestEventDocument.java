package com.browserfingerprint.portal.model;

import com.browserfingerprint.portal.dto.ClientContext;
import java.time.Instant;
import java.util.Map;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("guest_events")
@CompoundIndex(name = "fingerprint_occurred_idx", def = "{'fingerprintId': 1, 'occurredAt': -1}")
public class GuestEventDocument {

    @Id
    private String id;

    @Indexed
    private String fingerprintId;

    private String visitorId;

    @Indexed
    private String sessionId;

    @Indexed
    private String eventType;

    private String path;
    private String url;
    private String title;
    private String referrer;
    private Long durationMs;

    @Indexed
    private Instant occurredAt;

    private Map<String, Object> payload;
    private ClientContext clientContext;
    private String ipAddress;
    private Integer botScore;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFingerprintId() { return fingerprintId; }
    public void setFingerprintId(String fingerprintId) { this.fingerprintId = fingerprintId; }
    public String getVisitorId() { return visitorId; }
    public void setVisitorId(String visitorId) { this.visitorId = visitorId; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getReferrer() { return referrer; }
    public void setReferrer(String referrer) { this.referrer = referrer; }
    public Long getDurationMs() { return durationMs; }
    public void setDurationMs(Long durationMs) { this.durationMs = durationMs; }
    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
    public Map<String, Object> getPayload() { return payload; }
    public void setPayload(Map<String, Object> payload) { this.payload = payload; }
    public ClientContext getClientContext() { return clientContext; }
    public void setClientContext(ClientContext clientContext) { this.clientContext = clientContext; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public Integer getBotScore() { return botScore; }
    public void setBotScore(Integer botScore) { this.botScore = botScore; }
}
