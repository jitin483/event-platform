package com.addon.eventplatform.service;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Read-only numbers about one ticket category, used by JSP pages. */
@Getter
@AllArgsConstructor
public class TicketView {
    private final Long id;
    private final String name;
    private final int quantity;
    private final long sold;
    private final long remaining;
    private final boolean soldOut;
}
