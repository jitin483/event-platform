package com.addon.eventplatform.controller;

import com.addon.eventplatform.entity.SectionType;
import com.addon.eventplatform.security.AppPrincipal;
import com.addon.eventplatform.service.EventService;
import com.addon.eventplatform.service.LandingPageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ORG')")
@RequestMapping("/org/events/{eventId}/landing")
public class LandingPageController {
    private final EventService eventService;
    private final LandingPageService landingPageService;

    private String back(Long eventId) { return "redirect:/org/events/" + eventId + "/landing"; }

    @GetMapping
    public String builder(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId, Model model) {
        model.addAttribute("event", eventService.getOwnedEvent(eventId, me.getId()));
        model.addAttribute("sectionTypes", SectionType.values());
        return "org/landing-builder";
    }

    @PostMapping("/appearance")
    public String appearance(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                             @RequestParam String headline, @RequestParam(required = false) String tagline,
                             @RequestParam(required = false) String highlights, @RequestParam String themeColor,
                             @RequestParam String fontFamily, @RequestParam String layout,
                             @RequestParam(required = false) MultipartFile banner, RedirectAttributes redirect) {
        landingPageService.updateAppearance(eventId, me.getId(), headline, tagline, highlights, themeColor, fontFamily, layout, banner);
        redirect.addFlashAttribute("flashSuccess", "Appearance saved.");
        return back(eventId);
    }

    @PostMapping("/sections")
    public String add(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                      @RequestParam SectionType type, @RequestParam String title,
                      @RequestParam(required = false) String content, RedirectAttributes redirect) {
        landingPageService.addSection(eventId, me.getId(), type, title, content);
        redirect.addFlashAttribute("flashSuccess", "Section added.");
        return back(eventId);
    }

    @PostMapping("/sections/{sectionId}")
    public String update(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId, @PathVariable Long sectionId,
                         @RequestParam String title, @RequestParam(required = false) String content,
                         @RequestParam(required = false) MultipartFile image,
                         @RequestParam(defaultValue = "false") boolean removeImage, RedirectAttributes redirect) {
        landingPageService.updateSection(eventId, me.getId(), sectionId, title, content, image, removeImage);
        redirect.addFlashAttribute("flashSuccess", "Section saved.");
        return back(eventId);
    }

    @PostMapping("/sections/{sectionId}/delete")
    public String delete(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                         @PathVariable Long sectionId, RedirectAttributes redirect) {
        landingPageService.deleteSection(eventId, me.getId(), sectionId);
        redirect.addFlashAttribute("flashSuccess", "Section removed.");
        return back(eventId);
    }

    @PostMapping("/sections/{sectionId}/move")
    public String move(@AuthenticationPrincipal AppPrincipal me, @PathVariable Long eventId,
                       @PathVariable Long sectionId, @RequestParam String dir) {
        landingPageService.moveSection(eventId, me.getId(), sectionId, dir);
        return back(eventId);
    }
}
