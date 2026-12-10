package com.arel.library.model;

import com.arel.library.exception.InvalidInputException;
import com.arel.library.strategy.BorrowingStrategy;

import java.math.BigDecimal;

public abstract class Patron {
    private final String id;
    private final String name;
    private final BorrowingStrategy strategy;

    protected Patron(String id, String name, BorrowingStrategy strategy) {
        this.id = LibraryItem.requireText(id, "Patron ID");
        this.name = LibraryItem.requireText(name, "Patron name");
        if (strategy == null) {
            throw new InvalidInputException("A patron requires a borrowing strategy.");
        }
        this.strategy = strategy;
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final int borrowingLimit() {
        return strategy.borrowingLimit();
    }

    public final BigDecimal calculateOverdueFine(long overdueDays) {
        return strategy.calculateOverdueFine(overdueDays);
    }
}
