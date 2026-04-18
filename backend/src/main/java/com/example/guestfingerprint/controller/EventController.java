package com.example.guestfingerprint.controller;

import com.example.guestfingerprint.dto.EventRequest;
import com.example.guestfingerprint.model.GuestSession;
import com.example.guestfingerprint.service.GuestSessionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class EventController {
    private final GuestSessionService guestSessionService;

    public EventController(GuestSessionService guestSessionService) {
        this.guestSessionService = guestSessionService;
    }

    @PostMapping("/events")
    public ResponseEntity<GuestSession> recordEvent(@Valid @RequestBody EventRequest request) {
        GuestSession session = guestSessionService.recordEvent(request);
        return ResponseEntity.ok(session);
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<GuestSession>> getAllSessions() {
        return ResponseEntity.ok(guestSessionService.getAllSessions());
    }
}
