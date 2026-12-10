package com.arel.library.service;

import com.arel.library.exception.BorrowLimitExceededException;
import com.arel.library.exception.DuplicateItemException;
import com.arel.library.exception.DuplicatePatronException;
import com.arel.library.exception.InvalidDateException;
import com.arel.library.exception.InvalidInputException;
import com.arel.library.exception.InvalidPaymentException;
import com.arel.library.exception.InvalidReturnException;
import com.arel.library.exception.ItemNotAvailableException;
import com.arel.library.exception.ItemNotFoundException;
import com.arel.library.exception.LoanNotFoundException;
import com.arel.library.exception.PatronNotFoundException;
import com.arel.library.model.Book;
import com.arel.library.model.DVD;
import com.arel.library.model.Faculty;
import com.arel.library.model.LibraryItem;
import com.arel.library.model.Loan;
import com.arel.library.model.Magazine;
import com.arel.library.model.Student;
import com.arel.library.observer.ActivityLogObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryTest {

    private static final LocalDate BORROWED_ON = LocalDate.of(2026, 3, 10);
    private final Library library = new Library();
    private final Book book = new Book("B1", "Java");
    private final Student student = new Student("S1", "Ada");
    private final Faculty faculty = new Faculty("F1", "Deniz");

    @BeforeEach
    void registerBasePatrons() {
        library.registerPatron(student);
        library.registerPatron(faculty);
    }

    private Loan borrowBook(String patronId) {
        library.addItem(book);
        return library.borrowItem(book.getId(), patronId, BORROWED_ON);
    }

    private Loan assessStudentFine() {
        Loan loan = borrowBook(student.getId());
        return library.returnItem(loan.getId(), loan.getDueOn().plusDays(2));
    }

    private void borrowBooks(String patronId, int count) {
        for (int index = 0; index < count; index++) {
            String id = "Extra-" + index;
            library.addItem(new Book(id, "Java " + index));
            library.borrowItem(id, patronId, BORROWED_ON);
        }
    }

    @Test
    void addsBookToAvailableCatalog() {
        // Arrange
        LibraryItem item = new Book("I1", "Title");

        // Act
        library.addItem(item);

        // Assert
        assertTrue(library.isItemAvailable(item.getId()));
    }

    @Test
    void setsBookDueDateAfter14Days() {
        // Arrange
        LibraryItem item = new Book("I1", "Title");
        library.addItem(item);

        // Act
        Loan loan = library.borrowItem(item.getId(), student.getId(), BORROWED_ON);

        // Assert
        assertEquals(BORROWED_ON.plusDays(14), loan.getDueOn());
    }

    @Test
    void addsDVDToAvailableCatalog() {
        // Arrange
        LibraryItem item = new DVD("I1", "Title");

        // Act
        library.addItem(item);

        // Assert
        assertTrue(library.isItemAvailable(item.getId()));
    }

    @Test
    void setsDVDDueDateAfter7Days() {
        // Arrange
        LibraryItem item = new DVD("I1", "Title");
        library.addItem(item);

        // Act
        Loan loan = library.borrowItem(item.getId(), student.getId(), BORROWED_ON);

        // Assert
        assertEquals(BORROWED_ON.plusDays(7), loan.getDueOn());
    }

    @Test
    void addsMagazineToAvailableCatalog() {
        // Arrange
        LibraryItem item = new Magazine("I1", "Title");

        // Act
        library.addItem(item);

        // Assert
        assertTrue(library.isItemAvailable(item.getId()));
    }

    @Test
    void setsMagazineDueDateAfter3Days() {
        // Arrange
        LibraryItem item = new Magazine("I1", "Title");
        library.addItem(item);

        // Act
        Loan loan = library.borrowItem(item.getId(), student.getId(), BORROWED_ON);

        // Assert
        assertEquals(BORROWED_ON.plusDays(3), loan.getDueOn());
    }

    @Test
    void registersStudentForBorrowing() {
        // Arrange
        library.addItem(book);

        // Act
        Loan loan = library.borrowItem(book.getId(), student.getId(), BORROWED_ON);

        // Assert
        assertSame(student, loan.getPatron());
    }

    @Test
    void registersFacultyForBorrowing() {
        // Arrange
        library.addItem(book);

        // Act
        Loan loan = library.borrowItem(book.getId(), faculty.getId(), BORROWED_ON);

        // Assert
        assertSame(faculty, loan.getPatron());
    }

    @Test
    void rejectsDuplicateItemAcrossTypes() {
        // Arrange
        library.addItem(book);

        // Act and assert
        assertThrows(DuplicateItemException.class,
                () -> library.addItem(new DVD(book.getId(), "Duplicate")));
    }

    @Test
    void preservesOriginalItemAfterRejectedDuplicate() {
        // Arrange
        library.addItem(book);
        assertThrows(DuplicateItemException.class, () -> library.addItem(new DVD(book.getId(), "Duplicate")));

        // Act
        Loan loan = library.borrowItem(book.getId(), student.getId(), BORROWED_ON);

        // Assert
        assertSame(book, loan.getItem());
    }

    @Test
    void rejectsDuplicatePatronAcrossTypes() {
        // Act and assert
        assertThrows(DuplicatePatronException.class,
                () -> library.registerPatron(new Faculty(student.getId(), "Duplicate")));
    }

    @Test
    void preservesOriginalPatronAfterRejectedDuplicate() {
        // Arrange
        assertThrows(DuplicatePatronException.class,
                () -> library.registerPatron(new Faculty(student.getId(), "Duplicate")));

        // Act
        Loan loan = borrowBook(student.getId());

        // Assert
        assertSame(student, loan.getPatron());
    }

    @Test
    void marksBorrowedItemUnavailable() {
        // Act
        borrowBook(student.getId());

        // Assert
        assertFalse(library.isItemAvailable(book.getId()));
    }

    @Test
    void rejectsBorrowingAnItemThatIsAlreadyOnLoan() {
        // Arrange
        borrowBook(student.getId());

        // Act and assert
        assertThrows(ItemNotAvailableException.class,
                () -> library.borrowItem(book.getId(), faculty.getId(), BORROWED_ON));
    }

    @Test
    void rejectsBorrowingUnknownItem() {
        // Act and assert
        assertThrows(ItemNotFoundException.class,
                () -> library.borrowItem("missing", student.getId(), BORROWED_ON));
    }

    @Test
    void rejectsBorrowingByUnregisteredPatron() {
        // Arrange
        library.addItem(book);

        // Act and assert
        assertThrows(PatronNotFoundException.class,
                () -> library.borrowItem(book.getId(), "missing", BORROWED_ON));
    }

    @Test
    void rejectsBorrowBeyondStudentLimit() {
        // Arrange
        borrowBooks(student.getId(), 3);
        library.addItem(book);

        // Act and assert
        assertThrows(BorrowLimitExceededException.class,
                () -> library.borrowItem(book.getId(), student.getId(), BORROWED_ON));
    }

    @Test
    void rejectsBorrowBeyondFacultyLimit() {
        // Arrange
        borrowBooks(faculty.getId(), 5);
        library.addItem(book);

        // Act and assert
        assertThrows(BorrowLimitExceededException.class,
                () -> library.borrowItem(book.getId(), faculty.getId(), BORROWED_ON));
    }

    @Test
    void allowsBorrowingAgainAfterReturningAtLimit() {
        // Arrange
        Loan loan = borrowBook(student.getId());
        borrowBooks(student.getId(), 2);
        library.returnItem(loan.getId(), BORROWED_ON.plusDays(1));

        // Act
        Loan replacement = library.borrowItem(book.getId(), student.getId(), BORROWED_ON.plusDays(1));

        // Assert
        assertTrue(replacement.isActive());
    }

    @Test
    void makesReturnedItemAvailable() {
        // Arrange
        Loan loan = borrowBook(student.getId());

        // Act
        library.returnItem(loan.getId(), BORROWED_ON.plusDays(1));

        // Assert
        assertTrue(library.isItemAvailable(book.getId()));
    }

    @Test
    void assessesNoFineForEarlyReturn() {
        // Arrange
        Loan loan = borrowBook(student.getId());

        // Act
        library.returnItem(loan.getId(), BORROWED_ON.plusDays(1));

        // Assert
        assertEquals(BigDecimal.ZERO, library.getOutstandingFine(student.getId()));
    }

    @Test
    void assessesNoFineForDueDateReturn() {
        // Arrange
        Loan loan = borrowBook(student.getId());

        // Act
        library.returnItem(loan.getId(), loan.getDueOn());

        // Assert
        assertEquals(BigDecimal.ZERO, library.getOutstandingFine(student.getId()));
    }

    @Test
    void assessesStudentRateForLateReturn() {
        // Arrange
        Loan loan = borrowBook(student.getId());

        // Act
        library.returnItem(loan.getId(), loan.getDueOn().plusDays(3));

        // Assert
        assertEquals(BigDecimal.valueOf(15), library.getOutstandingFine(student.getId()));
    }

    @Test
    void assessesFacultyRateForLateReturn() {
        // Arrange
        Loan loan = borrowBook(faculty.getId());

        // Act
        library.returnItem(loan.getId(), loan.getDueOn().plusDays(3));

        // Assert
        assertEquals(BigDecimal.valueOf(6), library.getOutstandingFine(faculty.getId()));
    }

    @Test
    void addsFinesFromDifferentLoansToTheSameBalance() {
        // Arrange
        assessStudentFine();
        library.addItem(new DVD("D1", "Film"));
        Loan second = library.borrowItem("D1", student.getId(), BORROWED_ON.plusDays(16));

        // Act
        library.returnItem(second.getId(), second.getDueOn().plusDays(1));

        // Assert
        assertEquals(BigDecimal.valueOf(15), library.getOutstandingFine(student.getId()));
    }

    @Test
    void rejectsReturnBeforeBorrowingDate() {
        // Arrange
        Loan loan = borrowBook(student.getId());

        // Act and assert
        assertThrows(InvalidDateException.class,
                () -> library.returnItem(loan.getId(), BORROWED_ON.minusDays(1)));
    }

    @Test
    void rejectedReturnLeavesItemOnLoan() {
        // Arrange
        Loan loan = borrowBook(student.getId());

        // Act
        assertThrows(InvalidDateException.class,
                () -> library.returnItem(loan.getId(), BORROWED_ON.minusDays(1)));

        // Assert
        assertFalse(library.isItemAvailable(book.getId()));
    }

    @Test
    void rejectsSecondReturnOfSameLoan() {
        // Arrange
        Loan returned = assessStudentFine();

        // Act and assert
        assertThrows(InvalidReturnException.class,
                () -> library.returnItem(returned.getId(), returned.getDueOn().plusDays(3)));
    }

    @Test
    void duplicateReturnDoesNotAssessAnotherFine() {
        // Arrange
        Loan returned = assessStudentFine();

        // Act
        assertThrows(InvalidReturnException.class,
                () -> library.returnItem(returned.getId(), returned.getDueOn().plusDays(3)));

        // Assert
        assertEquals(BigDecimal.TEN, library.getOutstandingFine(student.getId()));
    }

    @Test
    void rejectsReturnOfUnknownLoan() {
        // Act and assert
        assertThrows(LoanNotFoundException.class, () -> library.returnItem(999, BORROWED_ON));
    }

    @Test
    void rejectsEstimateForUnknownLoan() {
        // Act and assert
        assertThrows(LoanNotFoundException.class, () -> library.calculateOverdueFine(999, BORROWED_ON));
    }

    @Test
    void estimatesFineUsingSuppliedDate() {
        // Arrange
        Loan loan = borrowBook(student.getId());

        // Act
        BigDecimal fine = library.calculateOverdueFine(loan.getId(), loan.getDueOn().plusDays(4));

        // Assert
        assertEquals(BigDecimal.valueOf(20), fine);
    }

    @Test
    void repeatingEstimateDoesNotMutateLibrary() {
        // Arrange
        Loan loan = borrowBook(student.getId());
        ActivityLogObserver log = new ActivityLogObserver();
        library.addObserver(log);
        LocalDate estimateDate = loan.getDueOn().plusDays(5);

        // Act
        BigDecimal first = library.calculateOverdueFine(loan.getId(), estimateDate);
        BigDecimal second = library.calculateOverdueFine(loan.getId(), estimateDate);

        // Assert
        assertEquals(first, second);
        assertEquals(BigDecimal.ZERO, library.getOutstandingFine(student.getId()));
        assertFalse(library.isItemAvailable(book.getId()));
        assertTrue(log.getEvents().isEmpty());
    }

    @Test
    void closedLoanFineStopsAtReturnDate() {
        // Arrange
        Loan returned = assessStudentFine();

        // Act
        BigDecimal fine = library.calculateOverdueFine(returned.getId(), returned.getDueOn().plusDays(8));

        // Assert
        assertEquals(BigDecimal.TEN, fine);
    }

    @Test
    void fullPaymentClearsBalance() {
        // Arrange
        assessStudentFine();

        // Act
        BigDecimal remaining = library.payFine(student.getId(), BigDecimal.TEN);

        // Assert
        assertEquals(BigDecimal.ZERO, remaining);
        assertEquals(remaining, library.getOutstandingFine(student.getId()));
    }

    @Test
    void partialPaymentKeepsUnpaidAmount() {
        // Arrange
        assessStudentFine();

        // Act
        BigDecimal remaining = library.payFine(student.getId(), new BigDecimal("2.50"));

        // Assert
        assertEquals(new BigDecimal("7.50"), remaining);
        assertEquals(remaining, library.getOutstandingFine(student.getId()));
    }

    @Test
    void rejectsZeroPayment() {
        // Arrange
        assessStudentFine();

        // Act and assert
        assertThrows(InvalidPaymentException.class, () -> library.payFine(student.getId(), BigDecimal.ZERO));
    }

    @Test
    void rejectsNegativePayment() {
        // Arrange
        assessStudentFine();

        // Act and assert
        assertThrows(InvalidPaymentException.class, () -> library.payFine(student.getId(), BigDecimal.valueOf(-1)));
    }

    @Test
    void rejectsExcessivePayment() {
        // Arrange
        assessStudentFine();

        // Act and assert
        assertThrows(InvalidPaymentException.class, () -> library.payFine(student.getId(), new BigDecimal("10.01")));
    }

    @Test
    void rejectsMissingPayment() {
        // Arrange
        assessStudentFine();

        // Act and assert
        assertThrows(InvalidPaymentException.class, () -> library.payFine(student.getId(), null));
    }

    @Test
    void rejectedPaymentPreservesBalance() {
        // Arrange
        assessStudentFine();

        // Act
        assertThrows(InvalidPaymentException.class, () -> library.payFine(student.getId(), BigDecimal.valueOf(11)));

        // Assert
        assertEquals(BigDecimal.TEN, library.getOutstandingFine(student.getId()));
    }

    @Test
    void rejectsPaymentByUnknownPatron() {
        // Act and assert
        assertThrows(PatronNotFoundException.class, () -> library.payFine("missing", BigDecimal.ONE));
    }

    @Test
    void rejectsNullItemRegistration() {
        // Act and assert
        assertThrows(InvalidInputException.class, () -> library.addItem(null));
    }

    @Test
    void rejectsNullPatronRegistration() {
        // Act and assert
        assertThrows(InvalidInputException.class, () -> library.registerPatron(null));
    }

    @Test
    void rejectsNullObserverRegistration() {
        // Act and assert
        assertThrows(InvalidInputException.class, () -> library.addObserver(null));
    }

    @Test
    void invalidBorrowingDateLeavesItemAvailable() {
        // Arrange
        library.addItem(book);

        // Act
        assertThrows(InvalidDateException.class,
                () -> library.borrowItem(book.getId(), student.getId(), null));

        // Assert
        assertTrue(library.isItemAvailable(book.getId()));
    }

    @Test
    void estimatesClosedLoanFineAtAnEarlierDate() {
        // Arrange
        Loan returned = assessStudentFine();

        // Act
        BigDecimal fine = library.calculateOverdueFine(returned.getId(), returned.getDueOn().plusDays(1));

        // Assert
        assertEquals(BigDecimal.valueOf(5), fine);
    }

    @Test
    void finesAreTrackedIndependentlyForEachPatron() {
        // Arrange
        Loan returned = assessStudentFine();
        Loan facultyLoan = library.borrowItem(book.getId(), faculty.getId(), returned.getReturnedOn().orElseThrow());

        // Act
        library.returnItem(facultyLoan.getId(), facultyLoan.getDueOn().plusDays(1));

        // Assert
        assertEquals(BigDecimal.TEN, library.getOutstandingFine(student.getId()));
        assertEquals(BigDecimal.valueOf(2), library.getOutstandingFine(faculty.getId()));
    }

    @Test
    void rejectsAvailabilityLookupForUnknownItem() {
        // Act and assert
        assertThrows(ItemNotFoundException.class, () -> library.isItemAvailable("missing"));
    }

    @Test
    void rejectsBalanceLookupForUnknownPatron() {
        // Act and assert
        assertThrows(PatronNotFoundException.class, () -> library.getOutstandingFine("missing"));
    }

    @Test
    void rejectedBorrowDoesNotConsumeLoanId() {
        // Arrange
        Loan first = borrowBook(student.getId());
        library.addItem(new DVD("D1", "Film"));

        // Act
        assertThrows(InvalidDateException.class, () -> library.borrowItem("D1", student.getId(), null));
        Loan next = library.borrowItem("D1", student.getId(), BORROWED_ON);

        // Assert
        assertEquals(first.getId() + 1, next.getId());
    }

    @Test
    void invalidReturnDoesNotChangeAnExistingFineBalance() {
        // Arrange
        Loan previous = assessStudentFine();
        Loan active = library.borrowItem(book.getId(), student.getId(), previous.getReturnedOn().orElseThrow());

        // Act
        assertThrows(InvalidDateException.class,
                () -> library.returnItem(active.getId(), active.getBorrowedOn().minusDays(1)));

        // Assert
        assertEquals(BigDecimal.TEN, library.getOutstandingFine(student.getId()));
    }

    @Test
    void anotherPatronsActiveLoansDoNotCountTowardStudentLimit() {
        // Arrange
        borrowBooks(faculty.getId(), 5);

        // Act
        Loan loan = borrowBook(student.getId());

        // Assert
        assertTrue(loan.isActive());
    }
}
