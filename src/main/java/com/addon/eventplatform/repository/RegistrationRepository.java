package com.addon.eventplatform.repository;

import com.addon.eventplatform.entity.Event;
import com.addon.eventplatform.entity.Registration;
import com.addon.eventplatform.entity.TicketCategory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    long countByEvent(Event event);
    long countByTicketCategory(TicketCategory ticketCategory);
    boolean existsByRegistrationCode(String code);
    boolean existsByEventAndParticipantEmailIgnoreCase(Event event, String email);
    Optional<Registration> findByRegistrationCodeAndEvent(String code, Event event);
    Optional<Registration> findByIdAndEvent(Long id, Event event);
    List<Registration> findByEvent(Event event);

    @Query("select count(r) from Registration r where r.event.organization.id = :orgId")
    long countByOrganization(@Param("orgId") Long orgId);

    @Query("select r from Registration r where r.event.organization.id = :orgId order by r.createdAt desc")
    List<Registration> findRecent(@Param("orgId") Long orgId, Pageable pageable);

    @Query("select r from Registration r where r.event = :event " +
           "and (:q = '' or lower(r.participantName) like lower(concat('%', :q, '%')) " +
           "  or lower(r.participantEmail) like lower(concat('%', :q, '%')) " +
           "  or r.participantPhone like concat('%', :q, '%')) " +
           "and (:ticketId = 0 or r.ticketCategory.id = :ticketId) " +
           "and r.createdAt >= :from and r.createdAt < :to order by r.createdAt desc")
    List<Registration> search(@Param("event") Event event, @Param("q") String q,
                              @Param("ticketId") Long ticketId,
                              @Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
