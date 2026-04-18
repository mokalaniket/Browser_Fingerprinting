package com.browserfingerprint.portal.service;

import com.browserfingerprint.portal.dto.BotSignals;
import com.browserfingerprint.portal.dto.BrowserSnapshot;
import com.browserfingerprint.portal.dto.ClientContext;
import com.browserfingerprint.portal.dto.GuestDashboardResponse;
import com.browserfingerprint.portal.dto.GuestEventRequest;
import com.browserfingerprint.portal.dto.GuestEventResponse;
import com.browserfingerprint.portal.dto.GuestSessionResponse;
import com.browserfingerprint.portal.dto.GuestStitchRequest;
import com.browserfingerprint.portal.dto.RecentEventSnapshot;
import com.browserfingerprint.portal.dto.ScreenSnapshot;
import com.browserfingerprint.portal.model.GuestEventDocument;
import com.browserfingerprint.portal.model.GuestSessionDocument;
import com.browserfingerprint.portal.repository.GuestEventRepository;
import com.browserfingerprint.portal.repository.GuestSessionRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class GuestTrackingService {

    private static final int MAX_RECENT_EVENTS = 10;

    private final GuestSessionRepository guestSessionRepository;
    private final GuestEventRepository guestEventRepository;
    private final HttpServletRequest request;

    public GuestTrackingService(GuestSessionRepository guestSessionRepository,
                                GuestEventRepository guestEventRepository,
                                HttpServletRequest request) {
        this.guestSessionRepository = guestSessionRepository;
        this.guestEventRepository = guestEventRepository;
        this.request = request;
    }

    public GuestEventResponse recordEvent(GuestEventRequest eventRequest) {
        Instant now = Instant.now();
        String ipAddress = resolveIpAddress();
        ClientContext clientContext = eventRequest.clientContext();

        List<GuestSessionDocument> matchingSessions = guestSessionRepository.findByFingerprintId(eventRequest.fingerprintId());
        GuestSessionDocument session = resolveSession(matchingSessions, eventRequest, ipAddress)
                .orElseGet(() -> createNewSession(eventRequest.fingerprintId(), now, ipAddress));

        if (session.getFingerprintHistory() == null) {
            session.setFingerprintHistory(new ArrayList<>());
        }
        if (!session.getFingerprintHistory().contains(eventRequest.fingerprintId())) {
            session.getFingerprintHistory().add(eventRequest.fingerprintId());
        }

        session.setLastSeen(now);
        session.setLastIp(ipAddress);
        session.setLastEventType(eventRequest.eventType());
        session.setLastPath(eventRequest.path());
        session.setLastUrl(eventRequest.url());
        session.setEventCount(session.getEventCount() + 1);
        int observedBotScore = scoreBotSignals(clientContext);
        session.setBotScore(Math.max(session.getBotScore(), observedBotScore));
        BrowserSnapshot browserSnapshot = extractBrowserSnapshot(clientContext);
        ScreenSnapshot screenSnapshot = extractScreenSnapshot(clientContext);
        BotSignals botSignals = extractBotSignals(clientContext);
        if (browserSnapshot != null) {
            session.setBrowser(browserSnapshot);
        }
        if (screenSnapshot != null) {
            session.setScreen(screenSnapshot);
        }
        if (botSignals != null) {
            session.setBotSignals(botSignals);
        }
        session.setMetadata(mergeMetadata(session.getMetadata(), eventRequest.payload()));
        session.setRecentEvents(addRecentEvent(session.getRecentEvents(), eventRequest, now));
        guestSessionRepository.save(session);

        GuestEventDocument event = new GuestEventDocument();
        event.setFingerprintId(eventRequest.fingerprintId());
        event.setVisitorId(eventRequest.visitorId());
        event.setSessionId(session.getId());
        event.setEventType(eventRequest.eventType());
        event.setPath(eventRequest.path());
        event.setUrl(eventRequest.url());
        event.setTitle(eventRequest.title());
        event.setReferrer(eventRequest.referrer());
        event.setDurationMs(eventRequest.durationMs());
        event.setOccurredAt(now);
        event.setPayload(eventRequest.payload());
        event.setClientContext(clientContext);
        event.setIpAddress(ipAddress);
        event.setBotScore(session.getBotScore());
        event = guestEventRepository.save(event);

        return new GuestEventResponse(
                event.getId(),
                session.getId(),
                session.getFingerprintId(),
                event.getEventType(),
                event.getOccurredAt(),
                session.getBotScore()
        );
    }

    private Optional<GuestSessionDocument> resolveSession(List<GuestSessionDocument> sessions,
                                                             GuestEventRequest eventRequest,
                                                             String ipAddress) {
        if (sessions == null || sessions.isEmpty()) {
            return Optional.empty();
        }

        if (sessions.size() == 1) {
            GuestSessionDocument candidate = sessions.get(0);
            if (isFingerprintCollision(candidate, eventRequest, ipAddress)) {
                return Optional.empty();
            }
            return Optional.of(candidate);
        }

        return sessions.stream()
                .filter(session -> !isFingerprintCollision(session, eventRequest, ipAddress))
                .findFirst();
    }

    private boolean isFingerprintCollision(GuestSessionDocument session,
                                           GuestEventRequest eventRequest,
                                           String ipAddress) {
        if (session == null || eventRequest == null) {
            return false;
        }
        ClientContext clientContext = eventRequest.clientContext();
        if (clientContext == null) {
            return false;
        }

        int mismatchScore = 0;

        BrowserSnapshot currentBrowser = clientContext.browser();
        ScreenSnapshot currentScreen = clientContext.screen();
        BrowserSnapshot existingBrowser = session.getBrowser();
        ScreenSnapshot existingScreen = session.getScreen();

        if (existingBrowser != null && currentBrowser != null) {
            if (!safeEquals(existingBrowser.browserType(), currentBrowser.browserType())) {
                mismatchScore += 3;
            }
            if (!safeEquals(existingBrowser.osType(), currentBrowser.osType())) {
                mismatchScore += 3;
            }
            if (!safeEquals(existingBrowser.platform(), currentBrowser.platform())) {
                mismatchScore += 2;
            }
            if (!safeEquals(existingBrowser.language(), currentBrowser.language())) {
                mismatchScore += 1;
            }
        }

        if (existingScreen != null && currentScreen != null) {
            if (!safeEquals(existingScreen.deviceType(), currentScreen.deviceType())) {
                mismatchScore += 2;
            }
            if (!safeEquals(existingScreen.width(), currentScreen.width())) {
                mismatchScore += 1;
            }
            if (!safeEquals(existingScreen.height(), currentScreen.height())) {
                mismatchScore += 1;
            }
        }

        if (!safeEquals(session.getLastIp(), ipAddress)) {
            mismatchScore += 2;
        }

        return mismatchScore >= 4;
    }

    private boolean safeEquals(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    public GuestSessionResponse stitchGuestToUser(GuestStitchRequest requestBody) {
        List<GuestSessionDocument> sessions = guestSessionRepository.findByFingerprintId(requestBody.fingerprintId());
        if (sessions.isEmpty()) {
            throw new IllegalArgumentException("No guest session found for fingerprintId " + requestBody.fingerprintId());
        }
        GuestSessionDocument session = sessions.stream()
                .max(Comparator.comparing(GuestSessionDocument::getLastSeen))
                .orElse(sessions.get(0));
        session.setStitchedUserId(requestBody.userId());
        session.setLastSeen(Instant.now());
        guestSessionRepository.save(session);
        return toResponse(session);
    }

    public List<GuestSessionResponse> getRecentSessions(int limit) {
        int safeLimit = normalizeLimit(limit);
        return guestSessionRepository.findByOrderByLastSeenDesc(PageRequest.of(0, safeLimit))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public GuestDashboardResponse getDashboard(int sessionLimit, int eventLimit) {
        int safeSessionLimit = normalizeLimit(sessionLimit);
        int safeEventLimit = normalizeLimit(eventLimit);
        return new GuestDashboardResponse(
                guestSessionRepository.count(),
                guestEventRepository.count(),
                getRecentSessions(safeSessionLimit),
                guestEventRepository.findByOrderByOccurredAtDesc(PageRequest.of(0, safeEventLimit))
                        .stream()
                        .map(this::toEventResponse)
                        .toList()
        );
    }

    private GuestSessionDocument createNewSession(String fingerprintId, Instant now, String ipAddress) {
        GuestSessionDocument session = new GuestSessionDocument();
        session.setFingerprintId(fingerprintId);
        session.setFirstSeen(now);
        session.setLastSeen(now);
        session.setFirstIp(ipAddress);
        session.setLastIp(ipAddress);
        session.setEventCount(0);
        session.setBotScore(0);
        session.setFingerprintHistory(new ArrayList<>(List.of(fingerprintId)));
        session.setRecentEvents(new ArrayList<>());
        session.setMetadata(new HashMap<>());
        return session;
    }

    private List<RecentEventSnapshot> addRecentEvent(List<RecentEventSnapshot> recentEvents,
                                                     GuestEventRequest eventRequest,
                                                     Instant now) {
        List<RecentEventSnapshot> updated = recentEvents == null ? new ArrayList<>() : new ArrayList<>(recentEvents);
        updated.add(0, new RecentEventSnapshot(
                eventRequest.eventType(),
                eventRequest.path(),
                eventRequest.url(),
                now,
                eventRequest.durationMs(),
                eventRequest.payload()
        ));
        if (updated.size() > MAX_RECENT_EVENTS) {
            return new ArrayList<>(updated.subList(0, MAX_RECENT_EVENTS));
        }
        return updated;
    }

    private Map<String, Object> mergeMetadata(Map<String, Object> current, Map<String, Object> payload) {
        Map<String, Object> merged = current == null ? new HashMap<>() : new HashMap<>(current);
        if (payload != null) {
            merged.putAll(payload);
        }
        return merged;
    }

    private GuestSessionResponse toResponse(GuestSessionDocument session) {
        return new GuestSessionResponse(
                session.getId(),
                session.getFingerprintId(),
                session.getFirstSeen(),
                session.getLastSeen(),
                session.getFirstIp(),
                session.getLastIp(),
                session.getLastEventType(),
                session.getLastPath(),
                session.getLastUrl(),
                session.getEventCount(),
                session.getBotScore(),
                session.getStitchedUserId(),
                session.getBrowser(),
                session.getScreen(),
                session.getBotSignals(),
                session.getRecentEvents(),
                session.getFingerprintHistory(),
                session.getMetadata()
        );
    }

    private GuestEventResponse toEventResponse(GuestEventDocument event) {
        return new GuestEventResponse(
                event.getId(),
                event.getSessionId(),
                event.getFingerprintId(),
                event.getEventType(),
                event.getOccurredAt(),
                event.getBotScore() == null ? 0 : event.getBotScore()
        );
    }

    private BrowserSnapshot extractBrowserSnapshot(ClientContext clientContext) {
        if (clientContext == null || clientContext.browser() == null) {
            return null;
        }
        return clientContext.browser();
    }

    private ScreenSnapshot extractScreenSnapshot(ClientContext clientContext) {
        if (clientContext == null) {
            return null;
        }
        return clientContext.screen();
    }

    private BotSignals extractBotSignals(ClientContext clientContext) {
        if (clientContext == null) {
            return null;
        }
        return clientContext.botSignals();
    }

    private int scoreBotSignals(ClientContext clientContext) {
        if (clientContext == null || clientContext.botSignals() == null) {
            return 0;
        }
        int score = 0;
        BotSignals signals = clientContext.botSignals();
        if (Boolean.TRUE.equals(signals.webdriver())) {
            score += 50;
        }
        if (Boolean.FALSE.equals(signals.hasPlugins())) {
            score += 15;
        }
        if (signals.pluginsCount() != null && signals.pluginsCount() == 0) {
            score += 10;
        }
        if (Boolean.TRUE.equals(signals.headlessHint())) {
            score += 20;
        }
        if (clientContext.maxTouchPoints() != null && clientContext.maxTouchPoints() == 0) {
            score += 5;
        }
        return Math.min(score, 100);
    }

    private int normalizeLimit(int limit) {
        if (limit <= 0) {
            return 12;
        }
        return Math.min(limit, 100);
    }

    private String resolveIpAddress() {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
