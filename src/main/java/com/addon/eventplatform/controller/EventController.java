package com.addon.eventplatform.controller;

import com.addon.eventplatform.dto.EventForm;
import com.addon.eventplatform.entity.Event;
import com.addon.eventplatform.security.AppPrincipal;
import com.addon.eventplatform.service.EventService;
import com.addon.eventplatform.service.PublicPageService;
import com.addon.eventplatform.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Organizer: create / edit / manage / preview events. */
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ORG')")
@RequestMapping("/org/events")
public class EventController {
    private final EventService eventService;
    private final RegistrationService registrationService;
    private final PublicPageService publicPageService;

    @Value("${app.base-url}")
    private String baseUrl;

    @GetMapping
    public String list(@AuthenticationPrincipal AppPrincipal me, Model model) {
        model.addAttribute("events", eventService.listForOrganization(me.getId()));
        return "org/events";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("eventForm", new EventForm());
        model.addAttribute("formAction", "/org/events");
        model.addAttribute("pageTitle", "Create event");
        return "org/event-form";
    }

    @PostMapping
    public String create(@AuthenticationPrincipal AppPrincipal me,
                         @Valid @ModelAttribute("eventForm") EventForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        extraValidation(form, result);
        if (result.hasErrors()) {
            model.addAttribute("formAction", "/org/events");
            model.addAttribute("pageTitle", "Create event");
            return "org/event-form";
        }
        Event e = eventService.create(me.getId(), form);
        redirect.addFlashAttribute("flashSuccess", "Event created. Now build the landing page, form and tickets, then publish.");
        return "redirect:/org/events/" + e.getId();
    }

    @GetMapping("/{id}")
    public String manage(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long id, Model model) {
        Event e = eventService.getOwnedEvent(id, me.getId());
        model.addAttribute("event", e);
        model.addAttribute("tickets", registrationService.ticketViews(e));
        model.addAttribute("totalRegistrations", registrationService.totalRegistrations(e));
        model.addAttribute("totalRemaining", registrationService.totalRemaining(e));
        model.addAttribute("publicUrl", baseUrl + "/event/" + e.getSlug());
        return "org/event-manage";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long id, Model model) {
        Event e = eventService.getOwnedEvent(id, me.getId());
        model.addAttribute("event", e);
        model.addAttribute("eventForm", EventForm.from(e));
        model.addAttribute("formAction", "/org/events/" + id + "/edit");
        model.addAttribute("pageTitle", "Edit event");
        return "org/event-form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long id,
                       @Valid @ModelAttribute("eventForm") EventForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        extraValidation(form, result);
        if (result.hasErrors()) {
            model.addAttribute("event", eventService.getOwnedEvent(id, me.getId()));
            model.addAttribute("formAction", "/org/events/" + id + "/edit");
            model.addAttribute("pageTitle", "Edit event");
            return "org/event-form";
        }
        eventService.update(id, me.getId(), form);
        redirect.addFlashAttribute("flashSuccess", "Event details saved.");
        return "redirect:/org/events/" + id;
    }

    @PostMapping("/{id}/status")
    public String status(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long id,
                         @RequestParam String action, RedirectAttributes redirect) {
        eventService.changeStatus(id, me.getId(), action);
        redirect.addFlashAttribute("flashSuccess", "Event updated (" + action + ").");
        return "redirect:/org/events/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long id, RedirectAttributes redirect) {
        eventService.delete(id, me.getId());
        redirect.addFlashAttribute("flashSuccess", "Event deleted.");
        return "redirect:/org/events";
    }

    @GetMapping("/{id}/preview")
    public String preview(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long id, Model model) {
        Event e = eventService.getOwnedEvent(id, me.getId());
        model.addAllAttributes(publicPageService.build(e));
        model.addAttribute("preview", true);
        return "public/event";
    }

    private void extraValidation(EventForm f, BindingResult r) {
        if (f.getStartTime() != null && f.getEndTime() != null && !f.getEndTime().isAfter(f.getStartTime()))
            r.rejectValue("endTime", "endTime.invalid", "End time must be after start time");
        if (!f.isOnline() && (f.getVenue() == null || f.getVenue().isBlank()))
            r.rejectValue("venue", "venue.required", "Venue is required for offline events");
        if (f.isOnline() && (f.getVenue() == null || f.getVenue().isBlank()))
            r.rejectValue("venue", "venue.required", "Add the meeting link or platform for online events");
    }
}
