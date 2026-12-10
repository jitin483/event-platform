package com.addon.eventplatform.service;

import com.addon.eventplatform.entity.Event;
import com.addon.eventplatform.entity.Registration;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class DashboardStats {
    private final long totalEvents;
    private final long activeEvents;
    private final long totalRegistrations;
    private final List<Event> upcoming;
    private final List<Event> past;
    private final List<Registration> recent;
}
