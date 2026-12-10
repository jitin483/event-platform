package com.addon.eventplatform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "events")
@Getter @Setter @NoArgsConstructor
public class Event {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id")
    private User organization;

    @Column(nullable = false, length = 200)
    private String name;

    /** Readable public URL part: /event/{slug}. Never changes after creation. */
    @Column(nullable = false, unique = true, length = 220)
    private String slug;

    @Column(length = 5000)
    private String description;
    @Column(length = 100)
    private String category;
    private LocalDate eventDate;
    private LocalTime startTime;
    private LocalTime endTime;
    @Column(length = 255)
    private String venue;
    private boolean online;
    @Column(length = 150)
    private String organizerName;
    @Column(length = 150)
    private String contactEmail;
    @Column(length = 30)
    private String contactPhone;
    private String bannerPath;
    private String logoPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status = EventStatus.DRAFT;

    /** Set by the platform admin to hide a reported event. */
    private boolean takenDown;

    // ---- ticketing / registration window ----
    private Integer maxRegistrations;     // null = unlimited
    private LocalDate registrationStart;  // null = open immediately
    private LocalDate registrationEnd;    // inclusive, null = until event

    // ---- landing page appearance ----
    @Column(length = 200)
    private String headline;
    @Column(length = 250)
    private String tagline;
    @Column(length = 2000)
    private String highlights;            // one highlight per line
    @Column(length = 7)
    private String themeColor = "#0d6efd";
    @Column(length = 20)
    private String fontFamily = "SANS";
    @Column(length = 20)
    private String layout = "CLASSIC";

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<EventSection> sections = new ArrayList<>();

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<FormField> formFields = new ArrayList<>();

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<TicketCategory> ticketCategories = new ArrayList<>();

    // ---- helpers used by JSP pages ----
    public String getDateDisplay() { return eventDate == null ? "" : eventDate.format(DATE_FMT); }

    public String getTimeDisplay() {
        if (startTime == null) return "";
        String s = startTime.format(TIME_FMT);
        return endTime == null ? s : s + " - " + endTime.format(TIME_FMT);
    }

    public boolean isPubliclyVisible() { return !takenDown && status != EventStatus.DRAFT; }

    public List<String> getHighlightList() {
        if (highlights == null || highlights.isBlank()) return List.of();
        return Arrays.stream(highlights.split("\\r?\\n")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
