package com.addon.eventplatform.service;

import com.addon.eventplatform.entity.Event;
import com.addon.eventplatform.entity.EventSection;
import com.addon.eventplatform.entity.SectionType;
import com.addon.eventplatform.exception.BusinessException;
import com.addon.eventplatform.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Landing page builder: appearance + add / edit / remove / reorder sections. */
@Service
@RequiredArgsConstructor
@Slf4j
public class LandingPageService {
    private static final Pattern COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");
    private static final Set<String> FONTS = Set.of("SANS", "SERIF", "MONO", "ROUNDED");
    private static final Set<String> LAYOUTS = Set.of("CLASSIC", "MODERN");
    private static final int MAX_SECTIONS = 20;

    private final EventService eventService;
    private final FileStorageService fileStorage;

    @Transactional
    public void updateAppearance(Long eventId, Long orgId, String headline, String tagline, String highlights,
                                 String themeColor, String fontFamily, String layout, MultipartFile banner) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        if (headline == null || headline.isBlank()) throw new BusinessException("Headline is required.");
        if (headline.length() > 200 || (tagline != null && tagline.length() > 250)
                || (highlights != null && highlights.length() > 2000))
            throw new BusinessException("Headline, tagline or highlights are too long.");
        if (!COLOR.matcher(themeColor).matches()) throw new BusinessException("Invalid color.");
        if (!FONTS.contains(fontFamily)) throw new BusinessException("Invalid font.");
        if (!LAYOUTS.contains(layout)) throw new BusinessException("Invalid layout.");

        e.setHeadline(headline.trim());
        e.setTagline(tagline == null ? null : tagline.trim());
        e.setHighlights(highlights);
        e.setThemeColor(themeColor);
        e.setFontFamily(fontFamily);
        e.setLayout(layout);
        String newBanner = fileStorage.store(banner, "events");
        if (newBanner != null) { fileStorage.deleteQuietly(e.getBannerPath()); e.setBannerPath(newBanner); }
        log.info("Landing appearance updated for event {}", eventId);
    }

    @Transactional
    public void addSection(Long eventId, Long orgId, SectionType type, String title, String content) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        if (e.getSections().size() >= MAX_SECTIONS) throw new BusinessException("Maximum " + MAX_SECTIONS + " sections allowed.");
        validateText(title, content);
        EventSection s = new EventSection();
        s.setEvent(e);
        s.setType(type);
        s.setTitle(title.trim());
        s.setContent(content);
        s.setSortOrder(sorted(e).size() + 1);
        e.getSections().add(s);
        log.info("Section {} added to event {}", type, eventId);
    }

    @Transactional
    public void updateSection(Long eventId, Long orgId, Long sectionId, String title, String content,
                              MultipartFile image, boolean removeImage) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        EventSection s = find(e, sectionId);
        validateText(title, content);
        s.setTitle(title.trim());
        s.setContent(content);
        if (removeImage) { fileStorage.deleteQuietly(s.getImagePath()); s.setImagePath(null); }
        String img = fileStorage.store(image, "sections");
        if (img != null) { fileStorage.deleteQuietly(s.getImagePath()); s.setImagePath(img); }
    }

    @Transactional
    public void deleteSection(Long eventId, Long orgId, Long sectionId) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        EventSection s = find(e, sectionId);
        fileStorage.deleteQuietly(s.getImagePath());
        e.getSections().remove(s);          // orphanRemoval deletes the row
        renumber(sorted(e));
        log.info("Section {} removed from event {}", sectionId, eventId);
    }

    @Transactional
    public void moveSection(Long eventId, Long orgId, Long sectionId, String direction) {
        Event e = eventService.getOwnedEvent(eventId, orgId);
        List<EventSection> list = sorted(e);
        int i = list.indexOf(find(e, sectionId));
        int j = "up".equals(direction) ? i - 1 : i + 1;
        if (j < 0 || j >= list.size()) return;
        EventSection tmp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, tmp);
        renumber(list);
    }

    // ---- helpers
    private List<EventSection> sorted(Event e) {
        List<EventSection> list = new ArrayList<>(e.getSections());
        list.sort(Comparator.comparingInt(EventSection::getSortOrder));
        return list;
    }

    private void renumber(List<EventSection> list) {
        for (int i = 0; i < list.size(); i++) list.get(i).setSortOrder(i + 1);
    }

    private EventSection find(Event e, Long sectionId) {
        return e.getSections().stream().filter(s -> s.getId().equals(sectionId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
    }

    private void validateText(String title, String content) {
        if (title == null || title.isBlank()) throw new BusinessException("Section title is required.");
        if (title.length() > 150) throw new BusinessException("Section title is too long.");
        if (content != null && content.length() > 5000) throw new BusinessException("Section content is too long (max 5000 characters).");
    }
}
