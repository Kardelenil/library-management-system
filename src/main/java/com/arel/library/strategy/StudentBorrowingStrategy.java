package com.arel.library.strategy;

import java.math.BigDecimal;

public final class StudentBorrowingStrategy implements BorrowingStrategy {
    private static final BigDecimal DAILY_RATE = BigDecimal.valueOf(5);

    @Override
    public int borrowingLimit() {
        return 3;
    }

    @Override
    public BigDecimal calculateOverdueFine(long overdueDays) {
        return DAILY_RATE.multiply(BigDecimal.valueOf(Math.max(0, overdueDays)));
    }
}
