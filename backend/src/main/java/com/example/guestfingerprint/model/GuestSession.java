package com.example.guestfingerprint.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "guest_sessions")
public class GuestSession {
    @Id
    private String id;
    private String fingerprintId;
    private String userId;
    private Instant firstSeen;
    private Instant lastSeen;
    private List<GuestEvent> events = new ArrayList<>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFingerprintId() { return fingerprintId; }
    public void setFingerprintId(String fingerprintId) { this.fingerprintId = fingerprintId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public Instant getFirstSeen() { return firstSeen; }
    public void setFirstSeen(Instant firstSeen) { this.firstSeen = firstSeen; }
    public Instant getLastSeen() { return lastSeen; }
    public void setLastSeen(Instant lastSeen) { this.lastSeen = lastSeen; }
    public List<GuestEvent> getEvents() { return events; }
    public void setEvents(List<GuestEvent> events) { this.events = events; }
    public void addEvent(GuestEvent event) { this.events.add(event); }
}
