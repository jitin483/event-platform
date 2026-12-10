package com.addon.eventplatform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "registrations")
@Getter @Setter @NoArgsConstructor
public class Registration {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String registrationCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_category_id")
    private TicketCategory ticketCategory;

    @Column(length = 150)
    private String participantName;
    @Column(length = 150)
    private String participantEmail;
    @Column(length = 30)
    private String participantPhone;

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "registration", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<RegistrationAnswer> answers = new ArrayList<>();

    public String getCreatedDisplay() { return createdAt == null ? "" : createdAt.format(FMT); }
}
