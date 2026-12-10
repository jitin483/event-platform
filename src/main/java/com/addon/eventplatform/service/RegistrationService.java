package com.addon.eventplatform.service;

import com.addon.eventplatform.entity.*;
import com.addon.eventplatform.exception.BusinessException;
import com.addon.eventplatform.exception.FormValidationException;
import com.addon.eventplatform.exception.ResourceNotFoundException;
import com.addon.eventplatform.repository.EventRepository;
import com.addon.eventplatform.repository.RegistrationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;

/** Public registration: validation, capacity rules, saving, confirmation email, participant search & CSV. */
@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9][0-9\\s-]{6,14}$");

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final MailService mailService;

    @Value("${app.base-url}")
    private String baseUrl;

    // ------------------------------------------------------------------ availability
    /** @return why registration is closed, or null when it is open. */
    public String registrationClosedReason(Event event) {
        if (event.getStatus() == EventStatus.CANCELLED) return "This event has been cancelled.";
        if (event.getStatus() == EventStatus.CLOSED) return "Registrations are closed for this event.";
        if (event.getStatus() == EventStatus.DRAFT) return "Registrations are not open yet.";
        LocalDate today = LocalDate.now();
        if (event.getRegistrationStart() != null && today.isBefore(event.getRegistrationStart()))
            return "Registration opens on " + event.getRegistrationStart() + ".";
        if (event.getRegistrationEnd() != null && today.isAfter(event.getRegistrationEnd()))
            return "Registration period has ended.";
        long sold = registrationRepository.countByEvent(event);
        if (event.getMaxRegistrations() != null && sold >= event.getMaxRegistrations())
            return "Sold out - maximum registrations reached.";
        boolean anySeat = event.getTicketCategories().stream()
                .anyMatch(t -> registrationRepository.countByTicketCategory(t) < t.getQuantity());
        return anySeat ? null : "All tickets are sold out.";
    }

    public List<TicketView> ticketViews(Event event) {
        long totalSold = registrationRepository.countByEvent(event);
        long eventLeft = event.getMaxRegistrations() == null ? Long.MAX_VALUE : Math.max(0, event.getMaxRegistrations() - totalSold);
        List<TicketView> views = new ArrayList<>();
        for (TicketCategory t : event.getTicketCategories()) {
            long sold = registrationRepository.countByTicketCategory(t);
            long left = Math.min(Math.max(0, t.getQuantity() - sold), eventLeft);
            views.add(new TicketView(t.getId(), t.getName(), t.getQuantity(), sold, left, left <= 0));
        }
        return views;
    }

    public long totalRegistrations(Event event) { return registrationRepository.countByEvent(event); }

    /** Seats left for the whole event, or null when unlimited. */
    public Long totalRemaining(Event event) {
        if (event.getMaxRegistrations() == null) return null;
        return Math.max(0, event.getMaxRegistrations() - registrationRepository.countByEvent(event));
    }

    // ------------------------------------------------------------------ register
    @Transactional
    public Registration register(String slug, Long ticketId, Map<String, String[]> params) {
        Event found = eventRepository.findBySlug(slug).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!found.isPubliclyVisible()) throw new ResourceNotFoundException("Event not available");
        // lock the event row: capacity checks below are now safe against concurrent visitors
        Event event = eventRepository.findByIdForUpdate(found.getId()).orElseThrow();

        String closed = registrationClosedReason(event);
        if (closed != null) throw new BusinessException(closed);

        Map<Long, String> values = new LinkedHashMap<>();
        Map<Long, String> errors = new LinkedHashMap<>();
        for (FormField f : event.getFormFields()) {
            String[] raw = params.get("f_" + f.getId());
            List<String> cleaned = raw == null ? List.of()
                    : Arrays.stream(raw).map(String::trim).filter(s -> !s.isEmpty()).toList();
            values.put(f.getId(), String.join(", ", cleaned));
            String error = validateField(f, cleaned);
            if (error != null) errors.put(f.getId(), error);
        }

        String ticketError = null;
        TicketCategory ticket = null;
        if (ticketId == null) {
            ticketError = "Please choose a ticket category.";
        } else {
            ticket = event.getTicketCategories().stream().filter(t -> t.getId().equals(ticketId)).findFirst().orElse(null);
            if (ticket == null) ticketError = "Invalid ticket category.";
            else if (registrationRepository.countByTicketCategory(ticket) >= ticket.getQuantity())
                ticketError = "This ticket category is sold out.";
        }

        String name = valueOfSystem(event, values, "NAME");
        String email = valueOfSystem(event, values, "EMAIL");
        String phone = valueOfSystem(event, values, "PHONE");
        if (!email.isEmpty() && registrationRepository.existsByEventAndParticipantEmailIgnoreCase(event, email)) {
            event.getFormFields().stream().filter(f -> "EMAIL".equals(f.getSystemKey())).findFirst()
                    .ifPresent(f -> errors.put(f.getId(), "This email is already registered for the event."));
        }

        if (!errors.isEmpty() || ticketError != null) throw new FormValidationException(errors, ticketError, values, ticketId);

        Registration reg = new Registration();
        reg.setEvent(event);
        reg.setTicketCategory(ticket);
        reg.setParticipantName(name);
        reg.setParticipantEmail(email);
        reg.setParticipantPhone(phone);
        reg.setRegistrationCode(newCode());
        for (FormField f : event.getFormFields()) {
            String v = values.get(f.getId());
            if (v == null || v.isEmpty()) continue;
            RegistrationAnswer a = new RegistrationAnswer();
            a.setRegistration(reg);
            a.setFieldLabel(f.getLabel());
            a.setAnswerValue(v);
            reg.getAnswers().add(a);
        }
        registrationRepository.save(reg);
        log.info("Registration {} saved: event={}, ticket={}", reg.getRegistrationCode(), event.getSlug(), ticket.getName());

        String where = event.isOnline() ? "Online - " + nz(event.getVenue()) : nz(event.getVenue());
        mailService.sendRegistrationConfirmation(email, name, event.getName(),
                event.getDateDisplay() + ", " + event.getTimeDisplay(), where, reg.getRegistrationCode(),
                baseUrl + "/event/" + event.getSlug() + "/confirmation/" + reg.getRegistrationCode());
        return reg;
    }

    public Registration getByCode(String slug, String code) {
        Event event = eventRepository.findBySlug(slug).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        return registrationRepository.findByRegistrationCodeAndEvent(code, event)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));
    }

    // ------------------------------------------------------------------ organizer: participants
    public List<Registration> search(Event event, String q, Long ticketId, LocalDate from, LocalDate to) {
        LocalDateTime start = (from == null ? LocalDate.of(1970, 1, 1) : from).atStartOfDay();
        LocalDateTime end = (to == null ? LocalDate.of(2999, 12, 31) : to).plusDays(1).atStartOfDay();
        return registrationRepository.search(event, q == null ? "" : q.trim(), ticketId == null ? 0L : ticketId, start, end);
    }

    public Registration getParticipant(Event event, Long registrationId) {
        return registrationRepository.findByIdAndEvent(registrationId, event)
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found"));
    }

    public void writeCsv(Event event, List<Registration> registrations, Writer w) throws IOException {
        List<String> labels = new ArrayList<>();
        event.getFormFields().forEach(f -> labels.add(f.getLabel()));
        for (Registration r : registrations)
            for (RegistrationAnswer a : r.getAnswers())
                if (!labels.contains(a.getFieldLabel())) labels.add(a.getFieldLabel());

        w.write('\uFEFF'); // BOM so Excel opens UTF-8 correctly
        List<String> header = new ArrayList<>(List.of("Registration ID", "Ticket Category", "Registered At"));
        header.addAll(labels);
        writeRow(w, header);
        for (Registration r : registrations) {
            Map<String, String> byLabel = new HashMap<>();
            r.getAnswers().forEach(a -> byLabel.put(a.getFieldLabel(), a.getAnswerValue()));
            List<String> row = new ArrayList<>(List.of(r.getRegistrationCode(), r.getTicketCategory().getName(), r.getCreatedDisplay()));
            labels.forEach(l -> row.add(byLabel.getOrDefault(l, "")));
            writeRow(w, row);
        }
    }

    // ------------------------------------------------------------------ helpers
    private String validateField(FormField f, List<String> vals) {
        if (vals.isEmpty()) return f.isRequired() ? f.getLabel() + " is required." : null;
        String joined = String.join(", ", vals);
        if (joined.length() > 2000) return "Answer is too long.";
        switch (f.getFieldType()) {
            case EMAIL:
                return EMAIL.matcher(joined).matches() ? null : "Enter a valid email address.";
            case PHONE:
                return PHONE.matcher(joined).matches() ? null : "Enter a valid phone number.";
            case NUMBER:
                try {
                    BigDecimal n = new BigDecimal(joined);
                    if (f.getMinRule() != null && n.compareTo(BigDecimal.valueOf(f.getMinRule())) < 0) return "Must be at least " + f.getMinRule() + ".";
                    if (f.getMaxRule() != null && n.compareTo(BigDecimal.valueOf(f.getMaxRule())) > 0) return "Must be at most " + f.getMaxRule() + ".";
                    return null;
                } catch (NumberFormatException ex) {
                    return "Enter a valid number.";
                }
            case DATE:
                try { LocalDate.parse(joined); return null; } catch (DateTimeParseException ex) { return "Enter a valid date."; }
            case DROPDOWN:
            case RADIO:
                return f.getOptionList().contains(joined) ? null : "Choose one of the listed options.";
            case CHECKBOX:
                return f.getOptionList().containsAll(vals) ? null : "Choose only the listed options.";
            default: // TEXT, TEXTAREA
                if (f.getMinRule() != null && joined.length() < f.getMinRule()) return "Enter at least " + f.getMinRule() + " characters.";
                if (f.getMaxRule() != null && joined.length() > f.getMaxRule()) return "Enter at most " + f.getMaxRule() + " characters.";
                if (f.getFieldType() == FieldType.TEXT && joined.length() > 255) return "Enter at most 255 characters.";
                return null;
        }
    }

    private String valueOfSystem(Event event, Map<Long, String> values, String key) {
        return event.getFormFields().stream().filter(f -> key.equals(f.getSystemKey())).findFirst()
                .map(f -> values.getOrDefault(f.getId(), "")).orElse("");
    }

    private String newCode() {
        String code;
        do { code = "REG-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(); }
        while (registrationRepository.existsByRegistrationCode(code));
        return code;
    }

    private void writeRow(Writer w, List<String> cells) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(csv(cells.get(i)));
        }
        w.write(sb.append("\r\n").toString());
    }

    /** Quotes the cell and neutralises spreadsheet formulas (CSV injection). */
    private String csv(String v) {
        if (v == null) v = "";
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) v = "'" + v;
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    private String nz(String s) { return s == null ? "" : s; }
}
