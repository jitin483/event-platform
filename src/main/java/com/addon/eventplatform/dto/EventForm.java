package com.addon.eventplatform.dto;

import com.addon.eventplatform.entity.Event;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter @Setter
public class EventForm {
    @NotBlank(message = "Event name is required") @Size(max = 200)
    private String name;

    @NotBlank(message = "Description is required") @Size(max = 5000)
    private String description;

    @NotBlank(message = "Category is required") @Size(max = 100)
    private String category;

    @NotNull(message = "Date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate eventDate;

    @NotNull(message = "Start time is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime endTime;

    private boolean online;

    @Size(max = 255)
    private String venue;

    @NotBlank(message = "Organizer name is required") @Size(max = 150)
    private String organizerName;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Enter a valid email address") @Size(max = 150)
    private String contactEmail;

    @Pattern(regexp = "^$|^\\+?[0-9][0-9\\s-]{6,14}$", message = "Enter a valid phone number")
    private String contactPhone;

    private MultipartFile banner;
    private MultipartFile logo;

    public static EventForm from(Event e) {
        EventForm f = new EventForm();
        f.name = e.getName();
        f.description = e.getDescription();
        f.category = e.getCategory();
        f.eventDate = e.getEventDate();
        f.startTime = e.getStartTime();
        f.endTime = e.getEndTime();
        f.online = e.isOnline();
        f.venue = e.getVenue();
        f.organizerName = e.getOrganizerName();
        f.contactEmail = e.getContactEmail();
        f.contactPhone = e.getContactPhone();
        return f;
    }
}
