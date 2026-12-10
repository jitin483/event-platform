package com.addon.eventplatform.service;

import com.addon.eventplatform.entity.Event;
import com.addon.eventplatform.entity.FieldType;
import com.addon.eventplatform.entity.FormField;
import com.addon.eventplatform.exception.BusinessException;
import com.addon.eventplatform.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Dynamic registration form builder. */
@Service
@RequiredArgsConstructor
@Slf4j
public class FormBuilderService {
    private static final int MAX_FIELDS = 30;
    private final EventService eventService;

    @Transactional
    public void addField(Long eventId, Long orgId, String label, FieldType type, boolean required,
                         String options, Integer minRule, Integer maxRule) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        if (e.getFormFields().size() >= MAX_FIELDS) throw new BusinessException("Maximum " + MAX_FIELDS + " fields allowed.");
        FormField f = new FormField();
        f.setEvent(e);
        f.setSortOrder(sorted(e).size() + 1);
        fill(f, label, type, required, options, minRule, maxRule);
        e.getFormFields().add(f);
        log.info("Form field '{}' ({}) added to event {}", f.getLabel(), type, eventId);
    }

    @Transactional
    public void addPreset(Long eventId, Long orgId, String preset) {
        switch (preset) {
            case "college" -> addField(eventId, orgId, "College / University", FieldType.TEXT, false, null, null, null);
            case "course" -> addField(eventId, orgId, "Course / Branch", FieldType.TEXT, false, null, null, null);
            case "year" -> addField(eventId, orgId, "Year of Study", FieldType.DROPDOWN, false,
                    "1st Year\n2nd Year\n3rd Year\n4th Year\nOther", null, null);
            case "company" -> addField(eventId, orgId, "Company", FieldType.TEXT, false, null, null, null);
            case "designation" -> addField(eventId, orgId, "Designation", FieldType.TEXT, false, null, null, null);
            case "age" -> addField(eventId, orgId, "Age", FieldType.NUMBER, false, null, 5, 120);
            case "gender" -> addField(eventId, orgId, "Gender", FieldType.RADIO, false, "Male\nFemale\nOther", null, null);
            case "address" -> addField(eventId, orgId, "Address", FieldType.TEXTAREA, false, null, null, null);
            default -> throw new BusinessException("Unknown preset.");
        }
    }

    @Transactional
    public void updateField(Long eventId, Long orgId, Long fieldId, String label, boolean required,
                            String options, Integer minRule, Integer maxRule) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        FormField f = find(e, fieldId);
        fill(f, label, f.getFieldType(), f.isProtectedField() || required, options, minRule, maxRule);
    }

    @Transactional
    public void deleteField(Long eventId, Long orgId, Long fieldId) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        FormField f = find(e, fieldId);
        if (f.isProtectedField()) throw new BusinessException("Name and Email are required for every registration and cannot be removed.");
        e.getFormFields().remove(f);
        renumber(sorted(e));
        log.info("Form field {} removed from event {}", fieldId, eventId);
    }

    @Transactional
    public void moveField(Long eventId, Long orgId, Long fieldId, String direction) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        List<FormField> list = sorted(e);
        int i = list.indexOf(find(e, fieldId));
        int j = "up".equals(direction) ? i - 1 : i + 1;
        if (j < 0 || j >= list.size()) return;
        FormField tmp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, tmp);
        renumber(list);
    }

    private void fill(FormField f, String label, FieldType type, boolean required, String options,
                      Integer minRule, Integer maxRule) {
        if (label == null || label.isBlank()) throw new BusinessException("Field label is required.");
        if (label.length() > 100) throw new BusinessException("Field label is too long.");
        if (type == null) throw new BusinessException("Choose a field type.");
        if (type.isChoice()) {
            if (options == null || options.isBlank()) throw new BusinessException("Add at least one option for " + type.getLabel() + " fields.");
            if (options.length() > 2000) throw new BusinessException("Options are too long.");
        }
        if (minRule != null && maxRule != null && minRule > maxRule) throw new BusinessException("Minimum cannot be greater than maximum.");
        boolean usesRules = type == FieldType.TEXT || type == FieldType.TEXTAREA || type == FieldType.NUMBER;
        f.setLabel(label.trim());
        f.setFieldType(type);
        f.setRequired(required);
        f.setOptions(type.isChoice() ? options : null);
        f.setMinRule(usesRules ? minRule : null);
        f.setMaxRule(usesRules ? maxRule : null);
    }

    private List<FormField> sorted(Event e) {
        List<FormField> list = new ArrayList<>(e.getFormFields());
        list.sort(Comparator.comparingInt(FormField::getSortOrder));
        return list;
    }

    private void renumber(List<FormField> list) {
        for (int i = 0; i < list.size(); i++) list.get(i).setSortOrder(i + 1);
    }

    private FormField find(Event e, Long fieldId) {
        return e.getFormFields().stream().filter(f -> f.getId().equals(fieldId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Field not found"));
    }
}
