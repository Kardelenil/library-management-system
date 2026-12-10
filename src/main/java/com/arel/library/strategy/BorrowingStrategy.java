package com.arel.library.strategy;

import java.math.BigDecimal;

public interface BorrowingStrategy {
    int borrowingLimit();

    /**
     * Returns the fine in TRY. Nonpositive overdue days produce zero.
     */
    BigDecimal calculateOverdueFine(long overdueDays);
}
