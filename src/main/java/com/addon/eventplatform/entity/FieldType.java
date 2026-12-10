package com.addon.eventplatform.entity;

public enum FieldType {
    TEXT("Short text"), TEXTAREA("Long text"), EMAIL("Email"), PHONE("Phone"), NUMBER("Number"),
    DROPDOWN("Dropdown"), RADIO("Radio buttons"), CHECKBOX("Checkboxes"), DATE("Date");

    private final String label;
    FieldType(String label) { this.label = label; }
    public String getLabel() { return label; }
    public boolean isChoice() { return this == DROPDOWN || this == RADIO || this == CHECKBOX; }
}
