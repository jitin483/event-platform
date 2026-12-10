package com.addon.eventplatform.service;

import com.addon.eventplatform.entity.Event;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/** Builds the model for the public landing page (also used for the organizer's preview). */
@Service
@RequiredArgsConstructor
public class PublicPageService {
    private final RegistrationService registrationService;

    public Map<String, Object> build(Event event) {
        Map<String, Object> model = new HashMap<>();
        model.put("event", event);
        model.put("tickets", registrationService.ticketViews(event));
        model.put("totalRemaining", registrationService.totalRemaining(event));
        model.put("closedReason", registrationService.registrationClosedReason(event));
        return model;
    }
}
