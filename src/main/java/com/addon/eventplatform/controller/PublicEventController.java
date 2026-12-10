package com.addon.eventplatform.controller;

import com.addon.eventplatform.entity.Event;
import com.addon.eventplatform.entity.Registration;
import com.addon.eventplatform.exception.FormValidationException;
import com.addon.eventplatform.service.EventService;
import com.addon.eventplatform.service.PublicPageService;
import com.addon.eventplatform.service.RegistrationService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;

/** Everything a visitor can do without logging in. */
@Controller
@RequiredArgsConstructor
public class PublicEventController {
    private final EventService eventService;
    private final PublicPageService publicPageService;
    private final RegistrationService registrationService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("events", eventService.publicUpcoming());
        return "index";
    }

    @GetMapping("/event/{slug}")
    public String landing(@PathVariable String slug, Model model) {
        Event event = eventService.getPublicEvent(slug);
        model.addAllAttributes(publicPageService.build(event));
        return "public/event";
    }

    @PostMapping("/event/{slug}/register")
    public String register(@PathVariable String slug, @RequestParam(required = false) Long ticketId,
                           HttpServletRequest request, Model model) {
        try {
            Registration reg = registrationService.register(slug, ticketId, request.getParameterMap());
            return "redirect:/event/" + slug + "/confirmation/" + reg.getRegistrationCode();
        } catch (FormValidationException ex) {
            Event event = eventService.getPublicEvent(slug);
            model.addAllAttributes(publicPageService.build(event));
            model.addAttribute("fieldErrors", ex.getFieldErrors());
            model.addAttribute("ticketError", ex.getTicketError());
            model.addAttribute("values", ex.getValues());
            model.addAttribute("selectedTicket", ex.getTicketId());
            model.addAttribute("formError", ex.getMessage());
            return "public/event";
        }
    }

    @GetMapping("/event/{slug}/confirmation/{code}")
    public String confirmation(@PathVariable String slug, @PathVariable String code, Model model) {
        Registration reg = registrationService.getByCode(slug, code);
        model.addAttribute("registration", reg);
        model.addAttribute("event", reg.getEvent());
        return "public/confirmation";
    }

    /** QR code image that encodes the registration ID (bonus: downloadable ticket). */
    @GetMapping(value = "/event/{slug}/ticket/{code}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public byte[] qr(@PathVariable String slug, @PathVariable String code) throws Exception {
        Registration reg = registrationService.getByCode(slug, code);
        BitMatrix matrix = new QRCodeWriter().encode(reg.getRegistrationCode(), BarcodeFormat.QR_CODE, 240, 240);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", out);
        return out.toByteArray();
    }
}
