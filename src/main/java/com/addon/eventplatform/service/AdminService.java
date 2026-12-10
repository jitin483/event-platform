package com.addon.eventplatform.service;

import com.addon.eventplatform.entity.Event;
import com.addon.eventplatform.entity.Role;
import com.addon.eventplatform.entity.User;
import com.addon.eventplatform.exception.BusinessException;
import com.addon.eventplatform.exception.ResourceNotFoundException;
import com.addon.eventplatform.repository.EventRepository;
import com.addon.eventplatform.repository.RegistrationRepository;
import com.addon.eventplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;

    public List<User> organizations() { return userRepository.findByRoleOrderByCreatedAtDesc(Role.ORG); }
    public List<Event> events() { return eventRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")); }
    public long totalRegistrations() { return registrationRepository.count(); }

    @Transactional
    public void toggleOrganization(Long id) {
        User u = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        if (u.getRole() != Role.ORG) throw new BusinessException("Only organization accounts can be changed.");
        u.setActive(!u.isActive());
        log.warn("Admin set organization {} active={}", u.getEmail(), u.isActive());
    }

    @Transactional
    public void toggleTakedown(Long eventId) {
        Event e = eventRepository.findById(eventId).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        e.setTakenDown(!e.isTakenDown());
        log.warn("Admin set event {} takenDown={}", e.getSlug(), e.isTakenDown());
    }
}
