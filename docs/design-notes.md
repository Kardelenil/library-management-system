# Design notes

## Model and state

`Library` holds typed maps for items, patrons, loans, and fine balances. Its lending methods validate the relevant records and prepare the new state before committing it. Availability and active-loan counts are derived from the recorded loans using stream queries. This gives the library one source for both checks.

`Loan` is an immutable snapshot. Returning a loan creates a closed snapshot with the same ID, which the library stores in place of the active snapshot. Code holding an earlier snapshot can still inspect the original borrow event. The loan computes the number of overdue days from explicit `LocalDate` values, and the patron's strategy computes the monetary amount. The estimate for a closed loan uses the earlier of the estimate date and the return date. Outstanding balances track actual assessments and payments independently of estimates.

## SOLID principles

| Principle | Application |
| --- | --- |
| Single Responsibility | `Loan` holds loan dates and calculates elapsed overdue days. `StudentBorrowingStrategy` and `FacultyBorrowingStrategy` define borrowing policy. `ActivityLogObserver` collects activity history. |
| Open/Closed | A new `LibraryItem` subclass can supply its loan period. A `Patron` subclass can supply a new strategy. The library can accept both through its existing API. |
| Liskov Substitution | `Book`, `DVD`, and `Magazine` all provide an ID, title, and positive loan period via `LibraryItem`. Both patron subtypes use the same registration, lending, and return contracts. |
| Interface Segregation | `LibraryObserver` exposes one callback. `BorrowingStrategy` contains only the two policy operations that patrons delegate. |
| Dependency Inversion | `Patron` receives a `BorrowingStrategy` through its constructor. `Library` invokes the `LibraryObserver` interface independently of the log and statistics implementations. |

## Strategy pattern

`Student` and `Faculty` select their respective policy when constructed. `Patron.borrowingLimit()` and `Patron.calculateOverdueFine(...)` delegate to the injected policy. `Library` can enforce the limit without inspecting a patron's concrete type. Both built-in policies return zero for nonpositive overdue days.

## Observer pattern

`Library` publishes a `LibraryEvent` after committing a borrow, return, or payment. Borrow and return events contain a loan snapshot. Payment events contain the patron ID and amount. Duplicate registration of the same observer is idempotent. The library delivers each event to a snapshot of the current registrations in registration order. If a callback throws a runtime exception, the operation stays committed and delivery continues to subsequent observers.

`ActivityLogObserver` exposes an unmodifiable snapshot of its event history. `LibraryStatisticsObserver` counts operations and totals assessed fines and payments from the events it receives.

## Exception hierarchy

The abstract `LibraryException` extends `RuntimeException`. Callers can catch the common base or handle specific errors.

| Exceptions | Condition |
| --- | --- |
| `DuplicateItemException`, `DuplicatePatronException` | The ID already exists in its registry. |
| `ItemNotFoundException`, `PatronNotFoundException`, `LoanNotFoundException` | The requested record does not exist. |
| `ItemNotAvailableException`, `BorrowLimitExceededException` | An item is already on loan or the patron has reached their active-loan limit. |
| `InvalidReturnException` | The loan is already closed. |
| `InvalidPaymentException` | The amount is missing, nonpositive, or exceeds the outstanding balance. |
| `InvalidDateException` | A required date is missing, precedes the borrowing date, or makes the due date unrepresentable. |
| `InvalidInputException` | A required model field, registry entry, strategy, or observer is invalid. |
