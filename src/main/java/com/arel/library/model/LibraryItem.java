package com.arel.library.model;

import com.arel.library.exception.InvalidInputException;

public abstract class LibraryItem {
    private final String id;
    private final String title;
    private final int loanPeriodDays;

    protected LibraryItem(String id, String title, int loanPeriodDays) {
        this.id = requireText(id, "Item ID");
        this.title = requireText(title, "Title");
        if (loanPeriodDays <= 0) {
            throw new InvalidInputException("Loan period must be positive.");
        }
        this.loanPeriodDays = loanPeriodDays;
    }

    static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(field + " must contain text.");
        }
        return value;
    }

    public final String getId() {
        return id;
    }

    public final String getTitle() {
        return title;
    }

    public final int getLoanPeriodDays() {
        return loanPeriodDays;
    }
}
