package com.browserfingerprint.portal.controller;

import com.browserfingerprint.portal.dto.GuestDashboardResponse;
import com.browserfingerprint.portal.dto.GuestEventRequest;
import com.browserfingerprint.portal.dto.GuestEventResponse;
import com.browserfingerprint.portal.dto.GuestSessionResponse;
import com.browserfingerprint.portal.dto.GuestStitchRequest;
import com.browserfingerprint.portal.service.GuestTrackingService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/guest")
public class GuestTrackingController {

    private final GuestTrackingService guestTrackingService;

    public GuestTrackingController(GuestTrackingService guestTrackingService) {
        this.guestTrackingService = guestTrackingService;
    }

    @PostMapping("/events")
    public GuestEventResponse trackEvent(@Valid @RequestBody GuestEventRequest request) {
        return guestTrackingService.recordEvent(request);
    }

    @PostMapping("/stitch")
    public GuestSessionResponse stitchGuestToUser(@Valid @RequestBody GuestStitchRequest request) {
        return guestTrackingService.stitchGuestToUser(request);
    }

    @GetMapping("/sessions/recent")
    public List<GuestSessionResponse> recentSessions(@RequestParam(defaultValue = "12") int limit) {
        return guestTrackingService.getRecentSessions(limit);
    }

    @GetMapping("/dashboard")
    public GuestDashboardResponse dashboard(@RequestParam(defaultValue = "12") int sessionLimit,
                                            @RequestParam(defaultValue = "24") int eventLimit) {
        return guestTrackingService.getDashboard(sessionLimit, eventLimit);
    }
}
