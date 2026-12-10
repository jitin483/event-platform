package com.addon.eventplatform.controller;

import com.addon.eventplatform.entity.Event;
import com.addon.eventplatform.security.AppPrincipal;
import com.addon.eventplatform.service.EventService;
import com.addon.eventplatform.service.RegistrationService;
import com.addon.eventplatform.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ORG')")
@RequestMapping("/org/events/{eventId}/tickets")
public class TicketController {
    private final EventService eventService;
    private final TicketService ticketService;
    private final RegistrationService registrationService;

    private String back(Long eventId) { return "redirect:/org/events/" + eventId + "/tickets"; }

    @GetMapping
    public String page(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId, Model model) {
        Event e = eventService.getOwnedEvent(eventId, me.getId());
        model.addAttribute("event", e);
        model.addAttribute("tickets", registrationService.ticketViews(e));
        model.addAttribute("totalRegistrations", registrationService.totalRegistrations(e));
        return "org/tickets";
    }

    @PostMapping("/settings")
    public String settings(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                           @RequestParam(required = false) Integer maxRegistrations,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationStart,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationEnd,
                           RedirectAttributes redirect) {
        ticketService.updateSettings(eventId, me.getId(), maxRegistrations, registrationStart, registrationEnd);
        redirect.addFlashAttribute("flashSuccess", "Registration settings saved.");
        return back(eventId);
    }

    @PostMapping
    public String add(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                      @RequestParam String name, @RequestParam(required = false) Integer quantity, RedirectAttributes redirect) {
        ticketService.add(eventId, me.getId(), name, quantity);
        redirect.addFlashAttribute("flashSuccess", "Ticket category added.");
        return back(eventId);
    }

    @PostMapping("/{ticketId}")
    public String update(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId, @PathVariable Long ticketId,
                         @RequestParam String name, @RequestParam(required = false) Integer quantity, RedirectAttributes redirect) {
        ticketService.update(eventId, me.getId(), ticketId, name, quantity);
        redirect.addFlashAttribute("flashSuccess", "Ticket category saved.");
        return back(eventId);
    }

    @PostMapping("/{ticketId}/delete")
    public String delete(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                         @PathVariable Long ticketId, RedirectAttributes redirect) {
        ticketService.delete(eventId, me.getId(), ticketId);
        redirect.addFlashAttribute("flashSuccess", "Ticket category deleted.");
        return back(eventId);
    }
}
