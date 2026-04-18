package com.example.guestfingerprint.service;

import com.example.guestfingerprint.dto.EventRequest;
import com.example.guestfingerprint.model.GuestEvent;
import com.example.guestfingerprint.model.GuestSession;
import com.example.guestfingerprint.repository.GuestSessionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class GuestSessionService {
    private static final int MAX_EVENTS = 100;

    private final GuestSessionRepository repository;

    public GuestSessionService(GuestSessionRepository repository) {
        this.repository = repository;
    }

    public GuestSession recordEvent(EventRequest request) {
        GuestSession session = repository.findByFingerprintId(request.getFingerprintId())
                .orElseGet(GuestSession::new);

        if (session.getFingerprintId() == null) {
            session.setFingerprintId(request.getFingerprintId());
            session.setFirstSeen(Instant.now());
        }

        if (request.getUserId() != null && !request.getUserId().isBlank()) {
            session.setUserId(request.getUserId());
        }

        session.setLastSeen(Instant.now());
        session.addEvent(buildEvent(request));

        trimEvents(session);
        return repository.save(session);
    }

    public List<GuestSession> getAllSessions() {
        return repository.findAll();
    }

    private GuestEvent buildEvent(EventRequest request) {
        return new GuestEvent(request.getEventType(), request.getPageUrl(),
                request.getTimestamp() != null ? request.getTimestamp() : Instant.now().toString(),
                request.getMetadata());
    }

    private void trimEvents(GuestSession session) {
        if (session.getEvents().size() > MAX_EVENTS) {
            int removeCount = session.getEvents().size() - MAX_EVENTS;
            session.getEvents().subList(0, removeCount).clear();
        }
    }
}
