package com.addon.eventplatform.entity;

public enum SectionType {
    ABOUT("About the Event"), SCHEDULE("Event Schedule"), SPEAKERS("Speakers / Guests"),
    SPONSORS("Sponsors"), VENUE("Venue Details"), FAQ("FAQs"), CONTACT("Contact Information"),
    CUSTOM("Custom Section");

    private final String label;
    SectionType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
