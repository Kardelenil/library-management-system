package com.arel.library.observer;

import com.arel.library.exception.InvalidDateException;
import com.arel.library.exception.InvalidPaymentException;
import com.arel.library.exception.ItemNotAvailableException;
import com.arel.library.model.Book;
import com.arel.library.model.Loan;
import com.arel.library.model.Student;
import com.arel.library.service.Library;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LibraryObserverTest {

    private static final LocalDate START = LocalDate.of(2026, 3, 10);
    private final Library library = new Library();
    private final ActivityLogObserver log = new ActivityLogObserver();

    @BeforeEach
    void setUp() {
        library.addItem(new Book("B1", "Java"));
        library.registerPatron(new Student("S1", "Ada"));
        library.addObserver(log);
    }

    private Loan borrow() {
        return library.borrowItem("B1", "S1", START);
    }

    private Loan returnLate(Loan loan) {
        return library.returnItem(loan.getId(), loan.getDueOn().plusDays(2));
    }


    @Test
    void registeredObserverReceivesBorrowEvent() {
        // Act
        Loan loan = borrow();

        // Assert
        assertEquals(List.of(new LibraryEvent(LibraryEvent.Type.BORROWED, "S1",
                Optional.of(loan), BigDecimal.ZERO)), log.getEvents());
    }

    @Test
    void observerReceivesReturnWithAssessedFine() {
        // Arrange
        Loan loan = borrow();

        // Act
        Loan returned = returnLate(loan);

        // Assert
        assertEquals(new LibraryEvent(LibraryEvent.Type.RETURNED, "S1",
                Optional.of(returned), BigDecimal.TEN), log.getEvents().get(1));
    }

    @Test
    void observerReceivesPaymentWithAmount() {
        // Arrange
        returnLate(borrow());

        // Act
        library.payFine("S1", BigDecimal.ONE);

        // Assert
        assertEquals(new LibraryEvent(LibraryEvent.Type.FINE_PAID, "S1",
                Optional.empty(), BigDecimal.ONE), log.getEvents().get(2));
    }

    @Test
    void removedObserverReceivesNoFurtherEvents() {
        // Arrange
        Loan loan = borrow();
        library.removeObserver(log);

        // Act
        returnLate(loan);

        // Assert
        assertEquals(1, log.getEvents().size());
    }

    @Test
    void registeringSameObserverTwiceStillDeliversOnce() {
        // Arrange
        library.addObserver(log);

        // Act
        borrow();

        // Assert
        assertEquals(1, log.getEvents().size());
    }

    @Test
    void rejectedBorrowEmitsNoEvent() {
        // Arrange
        borrow();

        // Act
        assertThrows(ItemNotAvailableException.class, this::borrow);

        // Assert
        assertEquals(1, log.getEvents().size());
    }

    @Test
    void rejectedReturnEmitsNoEvent() {
        // Arrange
        Loan loan = borrow();

        // Act
        assertThrows(InvalidDateException.class, () -> library.returnItem(loan.getId(), START.minusDays(1)));

        // Assert
        assertEquals(1, log.getEvents().size());
    }

    @Test
    void rejectedPaymentEmitsNoEvent() {
        // Arrange
        returnLate(borrow());

        // Act
        assertThrows(InvalidPaymentException.class, () -> library.payFine("S1", BigDecimal.valueOf(11)));

        // Assert
        assertEquals(2, log.getEvents().size());
    }

    @Test
    void activityLogReturnsAnUnmodifiableSnapshot() {
        // Arrange
        borrow();
        List<LibraryEvent> snapshot = log.getEvents();

        // Act and assert
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
    }

    @Test
    void activityLogSnapshotRetainsItsOriginalEvents() {
        // Arrange
        Loan loan = borrow();
        List<LibraryEvent> snapshot = log.getEvents();

        // Act
        returnLate(loan);

        // Assert
        assertEquals(1, snapshot.size());
    }

    @Test
    void statisticsSummarizeDeliveredEvents() {
        // Arrange
        LibraryStatisticsObserver statistics = new LibraryStatisticsObserver();
        library.addObserver(statistics);

        // Act
        returnLate(borrow());
        library.payFine("S1", BigDecimal.ONE);

        // Assert
        assertEquals(1, statistics.getBorrowCount());
        assertEquals(1, statistics.getReturnCount());
        assertEquals(1, statistics.getPaymentCount());
        assertEquals(BigDecimal.TEN, statistics.getFinesAssessed());
        assertEquals(BigDecimal.ONE, statistics.getFinesPaid());
    }

    @Test
    void observerSeesCommittedBorrowState() {
        // Arrange
        List<Boolean> availability = new ArrayList<>();
        library.addObserver(event -> availability.add(library.isItemAvailable("B1")));

        // Act
        borrow();

        // Assert
        assertEquals(List.of(false), availability);
    }

    @Test
    void observerExceptionDoesNotInterruptDelivery() {
        // Arrange
        ActivityLogObserver later = new ActivityLogObserver();
        library.addObserver(event -> {
            throw new IllegalStateException("Observer unavailable");
        });
        library.addObserver(later);

        // Act
        borrow();

        // Assert
        assertEquals(log.getEvents(), later.getEvents());
    }

    @Test
    void observerSeesCommittedReturnState() {
        // Arrange
        Loan loan = borrow();
        List<BigDecimal> balances = new ArrayList<>();
        library.addObserver(event -> balances.add(library.getOutstandingFine("S1")));

        // Act
        returnLate(loan);

        // Assert
        assertEquals(List.of(BigDecimal.TEN), balances);
    }

    @Test
    void observerSeesCommittedPaymentState() {
        // Arrange
        returnLate(borrow());
        List<BigDecimal> balances = new ArrayList<>();
        library.addObserver(event -> balances.add(library.getOutstandingFine("S1")));

        // Act
        library.payFine("S1", BigDecimal.ONE);

        // Assert
        assertEquals(List.of(BigDecimal.valueOf(9)), balances);
    }
}
