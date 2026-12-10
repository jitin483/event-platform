package com.addon.eventplatform.service;

import com.addon.eventplatform.dto.EventForm;
import com.addon.eventplatform.entity.*;
import com.addon.eventplatform.exception.BusinessException;
import com.addon.eventplatform.exception.ResourceNotFoundException;
import com.addon.eventplatform.repository.EventRepository;
import com.addon.eventplatform.repository.RegistrationRepository;
import com.addon.eventplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;
    private final FileStorageService fileStorage;

    // ------------------------------------------------------------------ access control
    /** THE ownership check. Every organizer action loads its event through this method. */
    public Event getOwnedEvent(Long eventId, Long orgId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event " + eventId + " not found"));
        if (!event.getOrganization().getId().equals(orgId)) {
            log.warn("SECURITY: organization {} tried to access event {} of organization {}",
                    orgId, eventId, event.getOrganization().getId());
            throw new AccessDeniedException("Not your event");
        }
        return event;
    }

    /** Public lookup: draft and taken-down events behave as if they do not exist. */
    public Event getPublicEvent(String slug) {
        Event e = eventRepository.findBySlug(slug).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!e.isPubliclyVisible()) throw new ResourceNotFoundException("Event not available");
        return e;
    }

    // ------------------------------------------------------------------ queries
    public List<Event> listForOrganization(Long orgId) {
        return eventRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
    }

    public List<Event> publicUpcoming() { return eventRepository.findPublicUpcoming(LocalDate.now()); }

    public DashboardStats dashboard(Long orgId) {
        LocalDate today = LocalDate.now();
        return new DashboardStats(
                eventRepository.countByOrganizationId(orgId),
                eventRepository.countByOrganizationIdAndStatus(orgId, EventStatus.PUBLISHED),
                registrationRepository.countByOrganization(orgId),
                eventRepository.findByOrganizationIdAndEventDateGreaterThanEqualOrderByEventDateAsc(orgId, today),
                eventRepository.findByOrganizationIdAndEventDateLessThanOrderByEventDateDesc(orgId, today),
                registrationRepository.findRecent(orgId, PageRequest.of(0, 8)));
    }

    // ------------------------------------------------------------------ create / update / delete
    @Transactional
    public Event create(Long orgId, EventForm f) {
        User org = userRepository.findById(orgId).orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        Event e = new Event();
        e.setOrganization(org);
        apply(e, f);
        e.setSlug(generateSlug(f.getName()));
        e.setHeadline(f.getName());
        e.setTagline(f.getCategory());
        e.setBannerPath(fileStorage.store(f.getBanner(), "events"));
        e.setLogoPath(fileStorage.store(f.getLogo(), "events"));
        initDefaults(e);
        Event saved = eventRepository.save(e);
        log.info("Event created: id={}, slug={}, org={}", saved.getId(), saved.getSlug(), orgId);
        return saved;
    }

    @Transactional
    public Event update(Long eventId, Long orgId, EventForm f) {
        Event e = getOwnedEvent(eventId, orgId);
        apply(e, f);
        String banner = fileStorage.store(f.getBanner(), "events");
        if (banner != null) { fileStorage.deleteQuietly(e.getBannerPath()); e.setBannerPath(banner); }
        String logo = fileStorage.store(f.getLogo(), "events");
        if (logo != null) { fileStorage.deleteQuietly(e.getLogoPath()); e.setLogoPath(logo); }
        log.info("Event updated: id={}", eventId);
        return e;
    }

    @Transactional
    public void changeStatus(Long eventId, Long orgId, String action) {
        Event e = getOwnedEvent(eventId, orgId);
        if (e.isTakenDown()) throw new BusinessException("This event was taken down by the platform admin.");
        switch (action) {
            case "publish" -> {
                if (e.getTicketCategories().isEmpty())
                    throw new BusinessException("Add at least one ticket category before publishing.");
                e.setStatus(EventStatus.PUBLISHED);
            }
            case "unpublish" -> e.setStatus(EventStatus.DRAFT);
            case "close" -> {
                if (e.getStatus() != EventStatus.PUBLISHED) throw new BusinessException("Only published events can be closed.");
                e.setStatus(EventStatus.CLOSED);
            }
            case "reopen" -> {
                if (e.getStatus() != EventStatus.CLOSED) throw new BusinessException("Registrations are not closed.");
                e.setStatus(EventStatus.PUBLISHED);
            }
            case "cancel" -> e.setStatus(EventStatus.CANCELLED);
            default -> throw new BusinessException("Unknown action: " + action);
        }
        log.info("Event {} status -> {} ({})", eventId, e.getStatus(), action);
    }

    @Transactional
    public void delete(Long eventId, Long orgId) {
        Event e = getOwnedEvent(eventId, orgId);
        List<String> files = new ArrayList<>();
        files.add(e.getBannerPath());
        files.add(e.getLogoPath());
        e.getSections().forEach(s -> files.add(s.getImagePath()));
        // registrations first (they reference ticket categories)
        registrationRepository.deleteAll(registrationRepository.findByEvent(e));
        registrationRepository.flush();
        eventRepository.delete(e);
        files.forEach(fileStorage::deleteQuietly);
        log.info("Event deleted: id={}, by org={}", eventId, orgId);
    }

    // ------------------------------------------------------------------ helpers
    private void apply(Event e, EventForm f) {
        e.setName(f.getName().trim());
        e.setDescription(f.getDescription().trim());
        e.setCategory(f.getCategory().trim());
        e.setEventDate(f.getEventDate());
        e.setStartTime(f.getStartTime());
        e.setEndTime(f.getEndTime());
        e.setOnline(f.isOnline());
        e.setVenue(f.getVenue() == null ? null : f.getVenue().trim());
        e.setOrganizerName(f.getOrganizerName().trim());
        e.setContactEmail(f.getContactEmail().trim());
        e.setContactPhone(f.getContactPhone() == null ? null : f.getContactPhone().trim());
    }

    private String generateSlug(String name) {
        String base = name.toLowerCase(Locale.ENGLISH).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-+|-+$)", "");
        if (base.isEmpty()) base = "event";
        if (base.length() > 80) base = base.substring(0, 80).replaceAll("-+$", "");
        String slug = base;
        while (eventRepository.existsBySlug(slug)) slug = base + "-" + UUID.randomUUID().toString().substring(0, 4);
        return slug;
    }

    /** New events start with all landing sections, a basic form and one ticket category. */
    private void initDefaults(Event e) {
        String where = e.isOnline() ? "Online event: " + nz(e.getVenue()) : nz(e.getVenue());
        String contact = nz(e.getOrganizerName()) + "\nEmail: " + nz(e.getContactEmail())
                + (e.getContactPhone() == null || e.getContactPhone().isBlank() ? "" : "\nPhone: " + e.getContactPhone());
        addSection(e, SectionType.ABOUT, "About the Event", e.getDescription(), 1);
        addSection(e, SectionType.SCHEDULE, "Event Schedule", "Add your agenda here, one item per line.", 2);
        addSection(e, SectionType.SPEAKERS, "Speakers / Guests", "Introduce your speakers here.", 3);
        addSection(e, SectionType.SPONSORS, "Sponsors", "List your sponsors here.", 4);
        addSection(e, SectionType.VENUE, "Venue Details", where, 5);
        addSection(e, SectionType.FAQ, "FAQs", "Q: Is registration free?\nA: Yes, registration is free.", 6);
        addSection(e, SectionType.CONTACT, "Contact Information", contact, 7);

        addField(e, "Full Name", FieldType.TEXT, "NAME", 1);
        addField(e, "Email Address", FieldType.EMAIL, "EMAIL", 2);
        addField(e, "Phone Number", FieldType.PHONE, "PHONE", 3);

        TicketCategory t = new TicketCategory();
        t.setEvent(e);
        t.setName("General Admission");
        t.setQuantity(100);
        e.getTicketCategories().add(t);
    }

    private void addSection(Event e, SectionType type, String title, String content, int order) {
        EventSection s = new EventSection();
        s.setEvent(e); s.setType(type); s.setTitle(title); s.setContent(content); s.setSortOrder(order);
        e.getSections().add(s);
    }

    private void addField(Event e, String label, FieldType type, String key, int order) {
        FormField f = new FormField();
        f.setEvent(e); f.setLabel(label); f.setFieldType(type); f.setSystemKey(key);
        f.setRequired(true); f.setSortOrder(order);
        e.getFormFields().add(f);
    }

    private String nz(String s) { return s == null ? "" : s; }
}
