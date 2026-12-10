package com.addon.eventplatform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Snapshot of one submitted answer (label is stored so old data survives form edits). */
@Entity
@Table(name = "registration_answers")
@Getter @Setter @NoArgsConstructor
public class RegistrationAnswer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registration_id")
    private Registration registration;

    @Column(nullable = false, length = 100)
    private String fieldLabel;

    @Column(length = 2000)
    private String answerValue;
}
