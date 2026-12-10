# Test coverage matrix

The matrix links public behavior to named JUnit tests in `src/test/java/com/arel/library`. It records behavioral coverage from the test suite and source review. Tests marked **via Library** exercise model or observer methods through the normal service entry point.

## Public API

| Class and public member | Test class | Test methods and evidence |
| --- | --- | --- |
| `Library.addItem(LibraryItem)` | `LibraryTest` | `addsBookToAvailableCatalog`, `addsDVDToAvailableCatalog`, `addsMagazineToAvailableCatalog`, `rejectsDuplicateItemAcrossTypes`, `preservesOriginalItemAfterRejectedDuplicate`, `rejectsNullItemRegistration` |
| `Library.registerPatron(Patron)` | `LibraryTest` | `registersStudentForBorrowing`, `registersFacultyForBorrowing`, `rejectsDuplicatePatronAcrossTypes`, `preservesOriginalPatronAfterRejectedDuplicate`, `rejectsNullPatronRegistration` |
| `Library.borrowItem(String, String, LocalDate)` | `LibraryTest` | `marksBorrowedItemUnavailable`, `setsBookDueDateAfter14Days`, `setsDVDDueDateAfter7Days`, `setsMagazineDueDateAfter3Days`, `rejectsBorrowingAnItemThatIsAlreadyOnLoan`, `rejectsBorrowingUnknownItem`, `rejectsBorrowingByUnregisteredPatron`, `rejectsBorrowBeyondStudentLimit`, `rejectsBorrowBeyondFacultyLimit`, `invalidBorrowingDateLeavesItemAvailable`, `rejectedBorrowDoesNotConsumeLoanId` |
| `Library.returnItem(long, LocalDate)` | `LibraryTest` | `makesReturnedItemAvailable`, `assessesNoFineForEarlyReturn`, `assessesNoFineForDueDateReturn`, `assessesStudentRateForLateReturn`, `assessesFacultyRateForLateReturn`, `rejectsReturnBeforeBorrowingDate`, `rejectsSecondReturnOfSameLoan`, `rejectsReturnOfUnknownLoan`, `invalidReturnDoesNotChangeAnExistingFineBalance` |
| `Library.calculateOverdueFine(long, LocalDate)` | `LibraryTest` | `estimatesFineUsingSuppliedDate`, `repeatingEstimateDoesNotMutateLibrary`, `rejectsEstimateForUnknownLoan`, `closedLoanFineStopsAtReturnDate`, `estimatesClosedLoanFineAtAnEarlierDate` |
| `Library.payFine(String, BigDecimal)` | `LibraryTest` | `fullPaymentClearsBalance`, `partialPaymentKeepsUnpaidAmount`, `rejectsZeroPayment`, `rejectsNegativePayment`, `rejectsExcessivePayment`, `rejectsMissingPayment`, `rejectsPaymentByUnknownPatron`, `rejectedPaymentPreservesBalance` |
| `Library.getOutstandingFine(String)` | `LibraryTest` | `assessesNoFineForDueDateReturn`, `addsFinesFromDifferentLoansToTheSameBalance`, `finesAreTrackedIndependentlyForEachPatron`, `partialPaymentKeepsUnpaidAmount`, `rejectsBalanceLookupForUnknownPatron` |
| `Library.isItemAvailable(String)` | `LibraryTest` | `addsBookToAvailableCatalog`, `marksBorrowedItemUnavailable`, `makesReturnedItemAvailable`, `rejectsAvailabilityLookupForUnknownItem` |
| `Library.addObserver(LibraryObserver)` | `LibraryObserverTest`, `LibraryTest` | `registeredObserverReceivesBorrowEvent`, `registeringSameObserverTwiceStillDeliversOnce`, `rejectsNullObserverRegistration` |
| `Library.removeObserver(LibraryObserver)` | `LibraryObserverTest` | `removedObserverReceivesNoFurtherEvents` |
| `Book(String, String)`, `DVD(String, String)`, `Magazine(String, String)` | `LibraryTest`, `LoanTest` | Three `sets…DueDateAfter…Days` tests listed above validate constructor policy through real loans. `rejectsBlankItemId` validates the inherited input check. |
| `Student(String, String)`, `Faculty(String, String)` | `LibraryTest`, `LoanTest` | `registersStudentForBorrowing`, `registersFacultyForBorrowing`, `rejectsBorrowBeyondStudentLimit`, `rejectsBorrowBeyondFacultyLimit`, `assessesStudentRateForLateReturn`, `assessesFacultyRateForLateReturn`, `rejectsBlankPatronName` |
| `Loan(long, LibraryItem, Patron, LocalDate)` | `LoanTest`, `LibraryTest` | `newLoanIsActive`, `rejectsNonpositiveLoanId`, `rejectsDateOutsideRepresentableLoanPeriod`, `invalidBorrowingDateLeavesItemAvailable` |
| `Loan.returnOn(LocalDate)` | `LoanTest`, `LibraryTest` | `returnCreatesClosedSnapshot`, `rejectsMissingReturnDate`, `rejectsReturnBeforeBorrowingDate` and `rejectsSecondReturnOfSameLoan` via Library |
| `Loan.calculateFine(LocalDate)` | `LoanTest`, `LibraryTest` | `rejectsEstimateBeforeBorrowing`; `assessesNoFineForDueDateReturn`, `estimatesFineUsingSuppliedDate`, `closedLoanFineStopsAtReturnDate`, and `estimatesClosedLoanFineAtAnEarlierDate` via Library |
| `Loan.isActive()` | `LoanTest` | `newLoanIsActive`, `returnCreatesClosedSnapshot` |
| `Patron.borrowingLimit()`, `Patron.calculateOverdueFine(long)` | `LoanTest`, `LibraryTest` | `patronUsesInjectedPolicy`; the two `rejectsBorrowBeyond…Limit` and two `assesses…RateForLateReturn` tests above also exercise delegation via Library |
| `BorrowingStrategy.borrowingLimit()` and both implementations | `BorrowingStrategyTest` | `studentStrategyAllowsThreeActiveLoans`, `facultyStrategyAllowsFiveActiveLoans` through interface references |
| `BorrowingStrategy.calculateOverdueFine(long)` and both implementations | `BorrowingStrategyTest` | `studentStrategyChargesFiveTryPerOverdueDay`, `facultyStrategyChargesTwoTryPerOverdueDay`, `studentStrategyChargesNothingForNegativeDays`, `facultyStrategyChargesNothingForZeroDays` through interface references |
| `LibraryObserver.onEvent(LibraryEvent)` | `LibraryObserverTest` | `observerSeesCommittedBorrowState`, `observerSeesCommittedReturnState`, `observerSeesCommittedPaymentState`, `observerExceptionDoesNotInterruptDelivery` |
| `ActivityLogObserver.onEvent(LibraryEvent)` | `LibraryObserverTest` | `registeredObserverReceivesBorrowEvent`, `observerReceivesReturnWithAssessedFine`, `observerReceivesPaymentWithAmount` via Library |
| `ActivityLogObserver.getEvents()` | `LibraryObserverTest` | `activityLogReturnsAnUnmodifiableSnapshot`, `activityLogSnapshotRetainsItsOriginalEvents` |
| `LibraryStatisticsObserver.onEvent(LibraryEvent)` and five statistics getters | `LibraryObserverTest` | `statisticsSummarizeDeliveredEvents` exercises all three event branches and asserts all five statistics |
| `LibraryEvent(Type, String, Optional<Loan>, BigDecimal)` and record components | `LibraryObserverTest` | `registeredObserverReceivesBorrowEvent`, `observerReceivesReturnWithAssessedFine`, `observerReceivesPaymentWithAmount` compare complete event records. `statisticsSummarizeDeliveredEvents` uses `type()` and `amount()` through the statistics observer. |
| All concrete exception constructors | `LibraryTest`, `LoanTest` | Exercised at the throw sites listed in the exception table below. |
| Default constructors for the service, strategies, and observers | `LibraryTest`, `BorrowingStrategyTest`, `LibraryObserverTest` | Instantiated in test fixtures or directly in the named behavior tests above. |

Basic item, patron, and loan getters are used where relevant in assertions and fixtures. The language supplies the record and enum utility methods. The protected extension constructors are also exercised by `LoanTest.rejectsNonpositiveLoanPeriod`, `LoanTest.rejectsMissingBorrowingStrategy`, and `LoanTest.patronUsesInjectedPolicy`.

## Business rules and state preservation

| Rule | Test class and methods |
| --- | --- |
| Catalog accepts all three item types. Patron registry accepts students and faculty. | `LibraryTest`: `addsBookToAvailableCatalog`, `addsDVDToAvailableCatalog`, `addsMagazineToAvailableCatalog`, `registersStudentForBorrowing`, `registersFacultyForBorrowing` |
| IDs are unique within each registry. Duplicate attempts preserve existing entries. | `LibraryTest`: `rejectsDuplicateItemAcrossTypes`, `rejectsDuplicatePatronAcrossTypes`, `preservesOriginalItemAfterRejectedDuplicate`, `preservesOriginalPatronAfterRejectedDuplicate` |
| Loan periods are 14, 7, and 3 days. | `LibraryTest`: `setsBookDueDateAfter14Days`, `setsDVDDueDateAfter7Days`, `setsMagazineDueDateAfter3Days` |
| Borrowing requires a registered patron and an available, registered item. | `LibraryTest`: `marksBorrowedItemUnavailable`, `rejectsBorrowingAnItemThatIsAlreadyOnLoan`, `rejectsBorrowingUnknownItem`, `rejectsBorrowingByUnregisteredPatron` |
| Student and faculty limits are 3 and 5 active loans per patron. Return releases capacity. | `LibraryTest`: `rejectsBorrowBeyondStudentLimit`, `rejectsBorrowBeyondFacultyLimit`, `allowsBorrowingAgainAfterReturningAtLimit`, `anotherPatronsActiveLoansDoNotCountTowardStudentLimit` |
| Return restores item availability and prevents a second return. | `LibraryTest`: `makesReturnedItemAvailable`, `rejectsSecondReturnOfSameLoan`; `LoanTest`: `returnCreatesClosedSnapshot` |
| Return dates must be on or after the borrowing date. Missing and unrepresentable dates are rejected. | `LibraryTest`: `rejectsReturnBeforeBorrowingDate`, `invalidBorrowingDateLeavesItemAvailable`; `LoanTest`: `returnCreatesClosedSnapshot`, `rejectsMissingReturnDate`, `rejectsDateOutsideRepresentableLoanPeriod`, `rejectsEstimateBeforeBorrowing` |
| Early and on-time returns are free. Late returns charge overdue days at 5 TRY for students and 2 TRY for faculty. | `LibraryTest`: `assessesNoFineForEarlyReturn`, `assessesNoFineForDueDateReturn`, `assessesStudentRateForLateReturn`, `assessesFacultyRateForLateReturn` |
| Fine estimates use the supplied date, cap at return, and leave state and observer history unchanged. | `LibraryTest`: `estimatesFineUsingSuppliedDate`, `repeatingEstimateDoesNotMutateLibrary`, `closedLoanFineStopsAtReturnDate`, `estimatesClosedLoanFineAtAnEarlierDate` |
| Returns assess each fine once. Multiple fines accumulate independently per patron. | `LibraryTest`: `duplicateReturnDoesNotAssessAnotherFine`, `addsFinesFromDifferentLoansToTheSameBalance`, `finesAreTrackedIndependentlyForEachPatron` |
| Full and partial `BigDecimal` payments reduce the outstanding balance. Missing, zero, negative, and excessive payments are rejected. | `LibraryTest`: `fullPaymentClearsBalance`, `partialPaymentKeepsUnpaidAmount`, `rejectsMissingPayment`, `rejectsZeroPayment`, `rejectsNegativePayment`, `rejectsExcessivePayment` |
| Rejected mutations preserve availability, loan IDs, and balances. | `LibraryTest`: `invalidBorrowingDateLeavesItemAvailable`, `rejectedBorrowDoesNotConsumeLoanId`, `rejectedReturnLeavesItemOnLoan`, `invalidReturnDoesNotChangeAnExistingFineBalance`, `rejectedPaymentPreservesBalance`, `duplicateReturnDoesNotAssessAnotherFine` |
| Notifications follow committed borrows, returns, and payments. Failed operations emit no success events. | `LibraryObserverTest`: `observerSeesCommittedBorrowState`, `observerSeesCommittedReturnState`, `observerSeesCommittedPaymentState`, `rejectedBorrowEmitsNoEvent`, `rejectedReturnEmitsNoEvent`, `rejectedPaymentEmitsNoEvent` |
| Observer membership, subscriber isolation, and immutable activity history. | `LibraryObserverTest`: `registeringSameObserverTwiceStillDeliversOnce`, `removedObserverReceivesNoFurtherEvents`, `observerExceptionDoesNotInterruptDelivery`, `activityLogReturnsAnUnmodifiableSnapshot`, `activityLogSnapshotRetainsItsOriginalEvents` |

## Custom exceptions

| Exception | Tests that trigger it |
| --- | --- |
| `DuplicateItemException` | `LibraryTest.rejectsDuplicateItemAcrossTypes`, `LibraryTest.preservesOriginalItemAfterRejectedDuplicate` |
| `DuplicatePatronException` | `LibraryTest.rejectsDuplicatePatronAcrossTypes`, `LibraryTest.preservesOriginalPatronAfterRejectedDuplicate` |
| `ItemNotFoundException` | `LibraryTest.rejectsBorrowingUnknownItem`, `LibraryTest.rejectsAvailabilityLookupForUnknownItem` |
| `PatronNotFoundException` | `LibraryTest.rejectsBorrowingByUnregisteredPatron`, `LibraryTest.rejectsPaymentByUnknownPatron`, `LibraryTest.rejectsBalanceLookupForUnknownPatron` |
| `ItemNotAvailableException` | `LibraryTest.rejectsBorrowingAnItemThatIsAlreadyOnLoan`, `LibraryObserverTest.rejectedBorrowEmitsNoEvent` |
| `BorrowLimitExceededException` | `LibraryTest.rejectsBorrowBeyondStudentLimit`, `LibraryTest.rejectsBorrowBeyondFacultyLimit` |
| `LoanNotFoundException` | `LibraryTest.rejectsReturnOfUnknownLoan`, `LibraryTest.rejectsEstimateForUnknownLoan` |
| `InvalidReturnException` | `LibraryTest.rejectsSecondReturnOfSameLoan`, `LibraryTest.duplicateReturnDoesNotAssessAnotherFine` |
| `InvalidPaymentException` | `LibraryTest.rejectsZeroPayment`, `LibraryTest.rejectsNegativePayment`, `LibraryTest.rejectsExcessivePayment`, `LibraryTest.rejectsMissingPayment`, `LibraryObserverTest.rejectedPaymentEmitsNoEvent` |
| `InvalidDateException` | `LibraryTest.rejectsReturnBeforeBorrowingDate`, `LibraryTest.invalidBorrowingDateLeavesItemAvailable`, `LoanTest.rejectsMissingReturnDate`, `LoanTest.rejectsEstimateBeforeBorrowing`, `LoanTest.rejectsDateOutsideRepresentableLoanPeriod` |
| `InvalidInputException` | `LibraryTest.rejectsNullItemRegistration`, `LibraryTest.rejectsNullPatronRegistration`, `LibraryTest.rejectsNullObserverRegistration`, `LoanTest.rejectsNonpositiveLoanId`, `LoanTest.rejectsBlankItemId`, `LoanTest.rejectsNonpositiveLoanPeriod`, `LoanTest.rejectsBlankPatronName`, `LoanTest.rejectsMissingBorrowingStrategy` |
| `LibraryException` (abstract base) | `LibraryExceptionTest.domainExceptionsCanBeCaughtThroughSharedUncheckedBase` catches a concrete domain failure through the base. |
