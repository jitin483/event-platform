package com.addon.eventplatform.controller;

import com.addon.eventplatform.security.AppPrincipal;
import com.addon.eventplatform.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ORG')")
public class DashboardController {
    private final EventService eventService;

    @GetMapping("/org/dashboard")
    public String dashboard(@AuthenticationPrincipal AppPrincipal me, Model model) {
        model.addAttribute("stats", eventService.dashboard(me.getId()));
        model.addAttribute("orgName", me.getDisplayName());
        return "org/dashboard";
    }
}
