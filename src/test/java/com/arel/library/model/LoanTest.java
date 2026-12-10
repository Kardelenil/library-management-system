package com.arel.library.model;

import com.arel.library.exception.InvalidDateException;
import com.arel.library.exception.InvalidInputException;
import com.arel.library.strategy.BorrowingStrategy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanTest {

    private static final LocalDate START = LocalDate.of(2026, 3, 10);
    private final Book book = new Book("B1", "Java");
    private final Patron patron = new Student("S1", "Ada");


    @Test
    void newLoanIsActive() {
        // Act
        Loan loan = new Loan(1, book, patron, START);

        // Assert
        assertTrue(loan.isActive());
        assertTrue(loan.getReturnedOn().isEmpty());
    }

    @Test
    void returnCreatesClosedSnapshot() {
        // Arrange
        Loan active = new Loan(1, book, patron, START);

        // Act
        Loan returned = active.returnOn(START);

        // Assert
        assertFalse(returned.isActive());
        assertEquals(START, returned.getReturnedOn().orElseThrow());
        assertTrue(active.isActive());
    }

    @Test
    void rejectsMissingReturnDate() {
        // Arrange
        Loan loan = new Loan(1, book, patron, START);

        // Act and assert
        assertThrows(InvalidDateException.class, () -> loan.returnOn(null));
    }

    @Test
    void rejectsEstimateBeforeBorrowing() {
        // Arrange
        Loan loan = new Loan(1, book, patron, START);

        // Act and assert
        assertThrows(InvalidDateException.class, () -> loan.calculateFine(START.minusDays(1)));
    }

    @Test
    void rejectsDateOutsideRepresentableLoanPeriod() {
        // Act and assert
        assertThrows(InvalidDateException.class, () -> new Loan(1, book, patron, LocalDate.MAX));
    }

    @Test
    void rejectsNonpositiveLoanId() {
        // Act and assert
        assertThrows(InvalidInputException.class, () -> new Loan(0, book, patron, START));
    }

    @Test
    void rejectsBlankItemId() {
        // Act and assert
        assertThrows(InvalidInputException.class, () -> new Book(" ", "Java"));
    }

    @Test
    void rejectsNonpositiveLoanPeriod() {
        // Act and assert
        assertThrows(InvalidInputException.class, () -> new LibraryItem("B2", "Title", 0) { });
    }

    @Test
    void rejectsBlankPatronName() {
        // Act and assert
        assertThrows(InvalidInputException.class, () -> new Student("S2", " "));
    }

    @Test
    void rejectsMissingBorrowingStrategy() {
        // Act and assert
        assertThrows(InvalidInputException.class, () -> new Patron("P1", "Guest", null) { });
    }

    @Test
    void patronUsesInjectedPolicy() {
        // Arrange
        BorrowingStrategy policy = new BorrowingStrategy() {
            @Override
            public int borrowingLimit() {
                return 1;
            }
        
            @Override
            public BigDecimal calculateOverdueFine(long overdueDays) {
                return BigDecimal.valueOf(3 * overdueDays);
            }
        };
        Patron guest = new Patron("P1", "Guest", policy) { };

        // Act
        int limit = guest.borrowingLimit();
        BigDecimal fine = guest.calculateOverdueFine(2);

        // Assert
        assertEquals(1, limit);
        assertEquals(BigDecimal.valueOf(6), fine);
    }
}
