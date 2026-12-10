package com.addon.eventplatform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One block of the landing page (About, Schedule, FAQ ...). */
@Entity
@Table(name = "event_sections")
@Getter @Setter @NoArgsConstructor
public class EventSection {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SectionType type;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 5000)
    private String content;

    private String imagePath;

    private int sortOrder;
}
