package com.browserfingerprint.portal.model;

import com.browserfingerprint.portal.dto.BotSignals;
import com.browserfingerprint.portal.dto.BrowserSnapshot;
import com.browserfingerprint.portal.dto.RecentEventSnapshot;
import com.browserfingerprint.portal.dto.ScreenSnapshot;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("guest_sessions")
public class GuestSessionDocument {

    @Id
    private String id;

    @Indexed
    private String fingerprintId;

    private Instant firstSeen;

    @Indexed
    private Instant lastSeen;

    private String firstIp;
    private String lastIp;
    private String lastEventType;
    private String lastPath;
    private String lastUrl;

    @Indexed
    private String stitchedUserId;

    private long eventCount;

    @Indexed
    private int botScore;

    private BrowserSnapshot browser;
    private ScreenSnapshot screen;
    private BotSignals botSignals;
    private List<RecentEventSnapshot> recentEvents = new ArrayList<>();
    private List<String> fingerprintHistory = new ArrayList<>();
    private Map<String, Object> metadata;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFingerprintId() { return fingerprintId; }
    public void setFingerprintId(String fingerprintId) { this.fingerprintId = fingerprintId; }
    public Instant getFirstSeen() { return firstSeen; }
    public void setFirstSeen(Instant firstSeen) { this.firstSeen = firstSeen; }
    public Instant getLastSeen() { return lastSeen; }
    public void setLastSeen(Instant lastSeen) { this.lastSeen = lastSeen; }
    public String getFirstIp() { return firstIp; }
    public void setFirstIp(String firstIp) { this.firstIp = firstIp; }
    public String getLastIp() { return lastIp; }
    public void setLastIp(String lastIp) { this.lastIp = lastIp; }
    public String getLastEventType() { return lastEventType; }
    public void setLastEventType(String lastEventType) { this.lastEventType = lastEventType; }
    public String getLastPath() { return lastPath; }
    public void setLastPath(String lastPath) { this.lastPath = lastPath; }
    public String getLastUrl() { return lastUrl; }
    public void setLastUrl(String lastUrl) { this.lastUrl = lastUrl; }
    public String getStitchedUserId() { return stitchedUserId; }
    public void setStitchedUserId(String stitchedUserId) { this.stitchedUserId = stitchedUserId; }
    public long getEventCount() { return eventCount; }
    public void setEventCount(long eventCount) { this.eventCount = eventCount; }
    public int getBotScore() { return botScore; }
    public void setBotScore(int botScore) { this.botScore = botScore; }
    public BrowserSnapshot getBrowser() { return browser; }
    public void setBrowser(BrowserSnapshot browser) { this.browser = browser; }
    public ScreenSnapshot getScreen() { return screen; }
    public void setScreen(ScreenSnapshot screen) { this.screen = screen; }
    public BotSignals getBotSignals() { return botSignals; }
    public void setBotSignals(BotSignals botSignals) { this.botSignals = botSignals; }
    public List<RecentEventSnapshot> getRecentEvents() { return recentEvents; }
    public void setRecentEvents(List<RecentEventSnapshot> recentEvents) { this.recentEvents = recentEvents; }
    public List<String> getFingerprintHistory() { return fingerprintHistory; }
    public void setFingerprintHistory(List<String> fingerprintHistory) { this.fingerprintHistory = fingerprintHistory; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
}
