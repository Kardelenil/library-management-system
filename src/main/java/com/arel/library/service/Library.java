package com.arel.library.service;

import com.arel.library.exception.BorrowLimitExceededException;
import com.arel.library.exception.DuplicateItemException;
import com.arel.library.exception.DuplicatePatronException;
import com.arel.library.exception.InvalidInputException;
import com.arel.library.exception.InvalidPaymentException;
import com.arel.library.exception.ItemNotAvailableException;
import com.arel.library.exception.ItemNotFoundException;
import com.arel.library.exception.LoanNotFoundException;
import com.arel.library.exception.PatronNotFoundException;
import com.arel.library.model.LibraryItem;
import com.arel.library.model.Loan;
import com.arel.library.model.Patron;
import com.arel.library.observer.LibraryEvent;
import com.arel.library.observer.LibraryObserver;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

public final class Library {
    private final Map<String, LibraryItem> items = new HashMap<>();
    private final Map<String, Patron> patrons = new HashMap<>();
    private final Map<Long, Loan> loans = new HashMap<>();
    private final Map<String, BigDecimal> outstandingFines = new HashMap<>();
    private final Set<LibraryObserver> observers = new LinkedHashSet<>();
    private long nextLoanId = 1;

    public void addItem(LibraryItem item) {
        if (item == null) {
            throw new InvalidInputException("Library item is required.");
        }
        if (items.putIfAbsent(item.getId(), item) != null) {
            throw new DuplicateItemException("Item ID " + item.getId() + " is already registered.");
        }
    }

    public void registerPatron(Patron patron) {
        if (patron == null) {
            throw new InvalidInputException("Patron is required.");
        }
        if (patrons.putIfAbsent(patron.getId(), patron) != null) {
            throw new DuplicatePatronException("Patron ID " + patron.getId() + " is already registered.");
        }
    }

    public Loan borrowItem(String itemId, String patronId, LocalDate borrowedOn) {
        LibraryItem item = requireItem(itemId);
        Patron patron = requirePatron(patronId);
        if (!available(itemId)) {
            throw new ItemNotAvailableException("Item " + itemId + " is already on loan.");
        }
        long activeCount = activeLoans()
                .filter(loan -> loan.getPatron().getId().equals(patronId))
                .count();
        if (activeCount >= patron.borrowingLimit()) {
            throw new BorrowLimitExceededException("Patron " + patronId + " has reached their borrowing limit.");
        }

        Loan loan = new Loan(nextLoanId, item, patron, borrowedOn);
        loans.put(loan.getId(), loan);
        nextLoanId++;
        notifyObservers(new LibraryEvent(LibraryEvent.Type.BORROWED, patronId,
                Optional.of(loan), BigDecimal.ZERO));
        return loan;
    }

    public Loan returnItem(long loanId, LocalDate returnedOn) {
        Loan returned = requireLoan(loanId).returnOn(returnedOn);
        String patronId = returned.getPatron().getId();
        BigDecimal assessedFine = returned.calculateFine(returnedOn);
        BigDecimal newBalance = balance(patronId).add(assessedFine);
        loans.put(loanId, returned);
        outstandingFines.put(patronId, newBalance);
        notifyObservers(new LibraryEvent(LibraryEvent.Type.RETURNED, patronId,
                Optional.of(returned), assessedFine));
        return returned;
    }

    public BigDecimal calculateOverdueFine(long loanId, LocalDate asOf) {
        return requireLoan(loanId).calculateFine(asOf);
    }

    public BigDecimal payFine(String patronId, BigDecimal amount) {
        requirePatron(patronId);
        BigDecimal currentBalance = balance(patronId);
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidPaymentException("Payment amount must be positive.");
        }
        if (amount.compareTo(currentBalance) > 0) {
            throw new InvalidPaymentException("Payment exceeds outstanding balance of " + currentBalance + " TRY.");
        }
        BigDecimal newBalance = currentBalance.subtract(amount);
        outstandingFines.put(patronId, newBalance);
        notifyObservers(new LibraryEvent(LibraryEvent.Type.FINE_PAID, patronId, Optional.empty(), amount));
        return newBalance;
    }

    public BigDecimal getOutstandingFine(String patronId) {
        requirePatron(patronId);
        return balance(patronId);
    }

    public boolean isItemAvailable(String itemId) {
        requireItem(itemId);
        return available(itemId);
    }

    public void addObserver(LibraryObserver observer) {
        if (observer == null) {
            throw new InvalidInputException("Library observer is required.");
        }
        observers.add(observer);
    }

    public void removeObserver(LibraryObserver observer) {
        observers.remove(observer);
    }

    private Stream<Loan> activeLoans() {
        return loans.values().stream().filter(Loan::isActive);
    }

    private boolean available(String itemId) {
        return activeLoans().noneMatch(loan -> loan.getItem().getId().equals(itemId));
    }

    private BigDecimal balance(String patronId) {
        return outstandingFines.getOrDefault(patronId, BigDecimal.ZERO);
    }

    private LibraryItem requireItem(String itemId) {
        LibraryItem item = items.get(itemId);
        if (item == null) {
            throw new ItemNotFoundException("No item registered with ID " + itemId + ".");
        }
        return item;
    }

    private Patron requirePatron(String patronId) {
        Patron patron = patrons.get(patronId);
        if (patron == null) {
            throw new PatronNotFoundException("No patron registered with ID " + patronId + ".");
        }
        return patron;
    }

    private Loan requireLoan(long loanId) {
        Loan loan = loans.get(loanId);
        if (loan == null) {
            throw new LoanNotFoundException("No loan exists with ID " + loanId + ".");
        }
        return loan;
    }

    private void notifyObservers(LibraryEvent event) {
        for (LibraryObserver observer : List.copyOf(observers)) {
            try {
                observer.onEvent(event);
            } catch (RuntimeException ignored) {
                // The operation has committed. Continue delivering to the other observers.
            }
        }
    }
}
