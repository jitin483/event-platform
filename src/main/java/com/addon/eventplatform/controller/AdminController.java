package com.addon.eventplatform.controller;

import com.addon.eventplatform.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Platform owner panel (bonus module). */
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin")
public class AdminController {
    private final AdminService adminService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("organizations", adminService.organizations());
        model.addAttribute("events", adminService.events());
        model.addAttribute("totalRegistrations", adminService.totalRegistrations());
        return "admin/dashboard";
    }

    @PostMapping("/organizations/{id}/toggle")
    public String toggleOrg(@PathVariable Long id, RedirectAttributes redirect) {
        adminService.toggleOrganization(id);
        redirect.addFlashAttribute("flashSuccess", "Organization status changed.");
        return "redirect:/admin";
    }

    @PostMapping("/events/{id}/takedown")
    public String takedown(@PathVariable Long id, RedirectAttributes redirect) {
        adminService.toggleTakedown(id);
        redirect.addFlashAttribute("flashSuccess", "Event visibility changed.");
        return "redirect:/admin";
    }
}
