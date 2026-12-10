package com.arel.library.observer;

import java.math.BigDecimal;

public final class LibraryStatisticsObserver implements LibraryObserver {
    private long borrowCount;
    private long returnCount;
    private long paymentCount;
    private BigDecimal finesAssessed = BigDecimal.ZERO;
    private BigDecimal finesPaid = BigDecimal.ZERO;

    @Override
    public void onEvent(LibraryEvent event) {
        switch (event.type()) {
            case BORROWED -> borrowCount++;
            case RETURNED -> {
                returnCount++;
                finesAssessed = finesAssessed.add(event.amount());
            }
            case FINE_PAID -> {
                paymentCount++;
                finesPaid = finesPaid.add(event.amount());
            }
        }
    }

    public long getBorrowCount() {
        return borrowCount;
    }

    public long getReturnCount() {
        return returnCount;
    }

    public long getPaymentCount() {
        return paymentCount;
    }

    public BigDecimal getFinesAssessed() {
        return finesAssessed;
    }

    public BigDecimal getFinesPaid() {
        return finesPaid;
    }
}
