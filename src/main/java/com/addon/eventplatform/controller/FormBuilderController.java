package com.addon.eventplatform.controller;

import com.addon.eventplatform.entity.FieldType;
import com.addon.eventplatform.security.AppPrincipal;
import com.addon.eventplatform.service.EventService;
import com.addon.eventplatform.service.FormBuilderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ORG')")
@RequestMapping("/org/events/{eventId}/form")
public class FormBuilderController {
    private final EventService eventService;
    private final FormBuilderService formBuilderService;

    private String back(Long eventId) { return "redirect:/org/events/" + eventId + "/form"; }

    @GetMapping
    public String builder(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId, Model model) {
        model.addAttribute("event", eventService.getOwnedEvent(eventId, me.getId()));
        model.addAttribute("fieldTypes", FieldType.values());
        return "org/form-builder";
    }

    @PostMapping("/fields")
    public String add(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                      @RequestParam String label, @RequestParam FieldType fieldType,
                      @RequestParam(defaultValue = "false") boolean required,
                      @RequestParam(required = false) String options,
                      @RequestParam(required = false) Integer minRule, @RequestParam(required = false) Integer maxRule,
                      RedirectAttributes redirect) {
        formBuilderService.addField(eventId, me.getId(), label, fieldType, required, options, minRule, maxRule);
        redirect.addFlashAttribute("flashSuccess", "Field added.");
        return back(eventId);
    }

    @PostMapping("/presets")
    public String preset(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                         @RequestParam String preset, RedirectAttributes redirect) {
        formBuilderService.addPreset(eventId, me.getId(), preset);
        redirect.addFlashAttribute("flashSuccess", "Field added.");
        return back(eventId);
    }

    @PostMapping("/fields/{fieldId}")
    public String update(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId, @PathVariable Long fieldId,
                         @RequestParam String label, @RequestParam(defaultValue = "false") boolean required,
                         @RequestParam(required = false) String options,
                         @RequestParam(required = false) Integer minRule, @RequestParam(required = false) Integer maxRule,
                         RedirectAttributes redirect) {
        formBuilderService.updateField(eventId, me.getId(), fieldId, label, required, options, minRule, maxRule);
        redirect.addFlashAttribute("flashSuccess", "Field saved.");
        return back(eventId);
    }

    @PostMapping("/fields/{fieldId}/delete")
    public String delete(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                         @PathVariable Long fieldId, RedirectAttributes redirect) {
        formBuilderService.deleteField(eventId, me.getId(), fieldId);
        redirect.addFlashAttribute("flashSuccess", "Field removed.");
        return back(eventId);
    }

    @PostMapping("/fields/{fieldId}/move")
    public String move(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                       @PathVariable Long fieldId, @RequestParam String dir) {
        formBuilderService.moveField(eventId, me.getId(), fieldId, dir);
        return back(eventId);
    }
}
