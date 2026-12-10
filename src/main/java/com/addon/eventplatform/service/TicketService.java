package com.addon.eventplatform.service;

import com.addon.eventplatform.entity.Event;
import com.addon.eventplatform.entity.TicketCategory;
import com.addon.eventplatform.exception.BusinessException;
import com.addon.eventplatform.exception.ResourceNotFoundException;
import com.addon.eventplatform.repository.RegistrationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** Ticket categories, capacity and the registration window. */
@Service
@RequiredArgsConstructor
@Slf4j
public class TicketService {
    private final EventService eventService;
    private final RegistrationRepository registrationRepository;

    @Transactional
    public void updateSettings(Long eventId, Long orgId, Integer max, LocalDate start, LocalDate end) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        if (max != null) {
            if (max < 1) throw new BusinessException("Maximum registrations must be at least 1.");
            long sold = registrationRepository.countByEvent(e);
            if (max < sold) throw new BusinessException("Maximum cannot be lower than the " + sold + " registrations already received.");
        }
        if (start != null && end != null && end.isBefore(start)) throw new BusinessException("End date cannot be before the start date.");
        e.setMaxRegistrations(max);
        e.setRegistrationStart(start);
        e.setRegistrationEnd(end);
        log.info("Ticket settings updated for event {}", eventId);
    }

    @Transactional
    public void add(Long eventId, Long orgId, String name, Integer quantity) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        validate(e, null, name, quantity);
        TicketCategory t = new TicketCategory();
        t.setEvent(e);
        t.setName(name.trim());
        t.setQuantity(quantity);
        e.getTicketCategories().add(t);
        log.info("Ticket category '{}' added to event {}", name, eventId);
    }

    @Transactional
    public void update(Long eventId, Long orgId, Long ticketId, String name, Integer quantity) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        TicketCategory t = find(e, ticketId);
        validate(e, t, name, quantity);
        long sold = registrationRepository.countByTicketCategory(t);
        if (quantity < sold) throw new BusinessException("Quantity cannot be lower than the " + sold + " tickets already booked.");
        t.setName(name.trim());
        t.setQuantity(quantity);
    }

    @Transactional
    public void delete(Long eventId, Long orgId, Long ticketId) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        TicketCategory t = find(e, ticketId);
        if (registrationRepository.countByTicketCategory(t) > 0)
            throw new BusinessException("This category already has registrations and cannot be deleted. Set its quantity to the booked number instead.");
        e.getTicketCategories().remove(t);
        log.info("Ticket category {} removed from event {}", ticketId, eventId);
    }

    private void validate(Event e, TicketCategory self, String name, Integer quantity) {
        if (name == null || name.isBlank()) throw new BusinessException("Category name is required.");
        if (name.length() > 100) throw new BusinessException("Category name is too long.");
        if (quantity == null || quantity < 1 || quantity > 1_000_000) throw new BusinessException("Quantity must be between 1 and 1,000,000.");
        boolean duplicate = e.getTicketCategories().stream()
                .anyMatch(t -> t != self && t.getName().equalsIgnoreCase(name.trim()));
        if (duplicate) throw new BusinessException("A category named '" + name.trim() + "' already exists.");
    }

    private TicketCategory find(Event e, Long ticketId) {
        return e.getTicketCategories().stream().filter(t -> t.getId().equals(ticketId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Ticket category not found"));
    }
}
