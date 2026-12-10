package com.arel.library.observer;

import com.arel.library.model.Loan;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * The amount is zero for a borrow, the fine assessed for a return,
 * and the amount received for a payment.
 */
public record LibraryEvent(Type type, String patronId, Optional<Loan> loan, BigDecimal amount) {
    public enum Type {
        BORROWED, RETURNED, FINE_PAID
    }
}
