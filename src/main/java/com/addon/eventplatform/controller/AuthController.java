package com.addon.eventplatform.controller;

import com.addon.eventplatform.dto.OrgRegistrationForm;
import com.addon.eventplatform.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final ObjectProvider<ClientRegistrationRepository> oauthClients;

    private boolean loggedIn(Authentication a) {
        return a != null && a.isAuthenticated() && !(a instanceof AnonymousAuthenticationToken);
    }

    @GetMapping("/login")
    public String login(Authentication auth, Model model) {
        if (loggedIn(auth)) return "redirect:/post-login";
        model.addAttribute("oauthEnabled", oauthClients.getIfAvailable() != null);
        return "auth/login";
    }

    /** Sends each role to its own home page after login. */
    @GetMapping("/post-login")
    public String postLogin(Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_ADMIN"));
        return admin ? "redirect:/admin" : "redirect:/org/dashboard";
    }

    @GetMapping("/register")
    public String registerForm(Authentication auth, Model model) {
        if (loggedIn(auth)) return "redirect:/post-login";
        model.addAttribute("form", new OrgRegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") OrgRegistrationForm form, BindingResult result,
                           RedirectAttributes redirect) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword()))
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        if (form.getEmail() != null && !result.hasFieldErrors("email") && userService.emailExists(form.getEmail()))
            result.rejectValue("email", "duplicate", "An account with this email already exists");
        if (result.hasErrors()) return "auth/register";

        userService.registerOrganization(form);
        redirect.addFlashAttribute("flashSuccess", "Account created. Please log in.");
        return "redirect:/login";
    }
}
