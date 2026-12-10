package com.arel.library.strategy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BorrowingStrategyTest {


    @Test
    void studentStrategyAllowsThreeActiveLoans() {
        // Arrange
        BorrowingStrategy strategy = new StudentBorrowingStrategy();

        // Act
        int limit = strategy.borrowingLimit();

        // Assert
        assertEquals(3, limit);
    }

    @Test
    void facultyStrategyAllowsFiveActiveLoans() {
        // Arrange
        BorrowingStrategy strategy = new FacultyBorrowingStrategy();

        // Act
        int limit = strategy.borrowingLimit();

        // Assert
        assertEquals(5, limit);
    }

    @Test
    void studentStrategyChargesFiveTryPerOverdueDay() {
        // Arrange
        BorrowingStrategy strategy = new StudentBorrowingStrategy();

        // Act
        BigDecimal fine = strategy.calculateOverdueFine(3);

        // Assert
        assertEquals(BigDecimal.valueOf(15), fine);
    }

    @Test
    void facultyStrategyChargesTwoTryPerOverdueDay() {
        // Arrange
        BorrowingStrategy strategy = new FacultyBorrowingStrategy();

        // Act
        BigDecimal fine = strategy.calculateOverdueFine(3);

        // Assert
        assertEquals(BigDecimal.valueOf(6), fine);
    }

    @Test
    void studentStrategyChargesNothingForNegativeDays() {
        // Arrange
        BorrowingStrategy strategy = new StudentBorrowingStrategy();

        // Act
        BigDecimal fine = strategy.calculateOverdueFine(-1);

        // Assert
        assertEquals(BigDecimal.ZERO, fine);
    }

    @Test
    void facultyStrategyChargesNothingForZeroDays() {
        // Arrange
        BorrowingStrategy strategy = new FacultyBorrowingStrategy();

        // Act
        BigDecimal fine = strategy.calculateOverdueFine(0);

        // Assert
        assertEquals(BigDecimal.ZERO, fine);
    }
}
