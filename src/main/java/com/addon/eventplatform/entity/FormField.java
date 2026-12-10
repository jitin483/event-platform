package com.addon.eventplatform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Arrays;
import java.util.List;

/** One question of the dynamic registration form. */
@Entity
@Table(name = "form_fields")
@Getter @Setter @NoArgsConstructor
public class FormField {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(nullable = false, length = 100)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FieldType fieldType;

    private boolean required;

    /** Options for dropdown / radio / checkbox - one per line (or comma separated). */
    @Column(length = 2000)
    private String options;

    private int sortOrder;

    /** NAME / EMAIL / PHONE marks the field copied into the registration summary columns. */
    @Column(length = 10)
    private String systemKey;

    /** Text: min length. Number: min value. */
    private Integer minRule;
    /** Text: max length. Number: max value. */
    private Integer maxRule;

    public List<String> getOptionList() {
        if (options == null || options.isBlank()) return List.of();
        return Arrays.stream(options.split("[\\r\\n,]+")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public boolean isProtectedField() { return "NAME".equals(systemKey) || "EMAIL".equals(systemKey); }
}
