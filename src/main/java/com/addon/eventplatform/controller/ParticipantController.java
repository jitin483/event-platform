package com.addon.eventplatform.controller;

import com.addon.eventplatform.entity.Event;
import com.addon.eventplatform.entity.Registration;
import com.addon.eventplatform.security.AppPrincipal;
import com.addon.eventplatform.service.EventService;
import com.addon.eventplatform.service.RegistrationService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ORG')")
@RequestMapping("/org/events/{eventId}/participants")
public class ParticipantController {
    private final EventService eventService;
    private final RegistrationService registrationService;

    @GetMapping
    public String list(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                       @RequestParam(required = false) String q, @RequestParam(required = false) Long ticket,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       Model model) {
        Event e = eventService.getOwnedEvent(eventId, me.getId());
        model.addAttribute("event", e);
        model.addAttribute("registrations", registrationService.search(e, q, ticket, from, to));
        return "org/participants";
    }

    @GetMapping("/{registrationId}")
    public String detail(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                         @PathVariable Long registrationId, Model model) {
        Event e = eventService.getOwnedEvent(eventId, me.getId());
        model.addAttribute("event", e);
        model.addAttribute("registration", registrationService.getParticipant(e, registrationId));
        return "org/participant";
    }

    @GetMapping("/export")
    public void export(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                       @RequestParam(required = false) String q, @RequestParam(required = false) Long ticket,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       HttpServletResponse response) throws IOException {
        Event e = eventService.getOwnedEvent(eventId, me.getId());
        List<Registration> rows = registrationService.search(e, q, ticket, from, to);
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + e.getSlug() + "-participants.csv\"");
        registrationService.writeCsv(e, rows, response.getWriter());
    }
}
