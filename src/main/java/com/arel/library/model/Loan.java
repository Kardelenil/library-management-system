package com.arel.library.model;

import com.arel.library.exception.InvalidDateException;
import com.arel.library.exception.InvalidInputException;
import com.arel.library.exception.InvalidReturnException;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public final class Loan {
    private final long id;
    private final LibraryItem item;
    private final Patron patron;
    private final LocalDate borrowedOn;
    private final LocalDate dueOn;
    private final Optional<LocalDate> returnedOn;

    public Loan(long id, LibraryItem item, Patron patron, LocalDate borrowedOn) {
        if (id <= 0 || item == null || patron == null) {
            throw new InvalidInputException("A loan requires a positive ID, an item and a patron.");
        }
        if (borrowedOn == null) {
            throw new InvalidDateException("Borrowing date is required.");
        }
        this.id = id;
        this.item = item;
        this.patron = patron;
        this.borrowedOn = borrowedOn;
        try {
            this.dueOn = borrowedOn.plusDays(item.getLoanPeriodDays());
        } catch (DateTimeException exception) {
            throw new InvalidDateException("Borrowing date leaves no room for the loan period.");
        }
        this.returnedOn = Optional.empty();
    }

    private Loan(Loan active, LocalDate returnDate) {
        this.id = active.id;
        this.item = active.item;
        this.patron = active.patron;
        this.borrowedOn = active.borrowedOn;
        this.dueOn = active.dueOn;
        this.returnedOn = Optional.of(returnDate);
    }

    public Loan returnOn(LocalDate date) {
        if (!isActive()) {
            throw new InvalidReturnException("Loan " + id + " has already been returned.");
        }
        validateDate(date);
        return new Loan(this, date);
    }

    public BigDecimal calculateFine(LocalDate asOf) {
        validateDate(asOf);
        LocalDate cutoff = returnedOn.filter(date -> date.isBefore(asOf)).orElse(asOf);
        long overdueDays = Math.max(0, ChronoUnit.DAYS.between(dueOn, cutoff));
        return patron.calculateOverdueFine(overdueDays);
    }

    private void validateDate(LocalDate date) {
        if (date == null || date.isBefore(borrowedOn)) {
            throw new InvalidDateException("Date must be on or after borrowing date " + borrowedOn + ".");
        }
    }

    public boolean isActive() {
        return returnedOn.isEmpty();
    }

    public long getId() {
        return id;
    }

    public LibraryItem getItem() {
        return item;
    }

    public Patron getPatron() {
        return patron;
    }

    public LocalDate getBorrowedOn() {
        return borrowedOn;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }

    public Optional<LocalDate> getReturnedOn() {
        return returnedOn;
    }
}
