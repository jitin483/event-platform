package com.addon.eventplatform.repository;

import com.addon.eventplatform.entity.Event;
import com.addon.eventplatform.entity.EventStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {
    Optional<Event> findBySlug(String slug);
    boolean existsBySlug(String slug);

    List<Event> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
    long countByOrganizationId(Long organizationId);
    long countByOrganizationIdAndStatus(Long organizationId, EventStatus status);
    List<Event> findByOrganizationIdAndEventDateGreaterThanEqualOrderByEventDateAsc(Long orgId, LocalDate date);
    List<Event> findByOrganizationIdAndEventDateLessThanOrderByEventDateDesc(Long orgId, LocalDate date);

    @Query("select e from Event e where e.status = com.addon.eventplatform.entity.EventStatus.PUBLISHED " +
           "and e.takenDown = false and e.eventDate >= :today order by e.eventDate asc")
    List<Event> findPublicUpcoming(@Param("today") LocalDate today);

    /** Row lock so two visitors cannot take the last seat at the same time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Event e where e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);
}
