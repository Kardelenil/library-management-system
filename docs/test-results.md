# Final audit and test results

The final `mvn clean test` run completed on December 10, 2026 with `BUILD SUCCESS`. It used Amazon Corretto 17.0.21.1, Maven 3.9.11, and JUnit 5.11.4. Maven compiled 28 production Java files and 5 test Java files with release 17. The counts below come from the Surefire XML reports.

| Test class | Run | Failures | Errors | Skipped |
| --- | ---: | ---: | ---: | ---: |
| `LibraryExceptionTest` | 1 | 0 | 0 | 0 |
| `LoanTest` | 11 | 0 | 0 | 0 |
| `LibraryObserverTest` | 15 | 0 | 0 | 0 |
| `LibraryTest` | 53 | 0 | 0 | 0 |
| `BorrowingStrategyTest` | 6 | 0 | 0 | 0 |
| **Total** | 86 | 0 | 0 | 0 |

Maven writes XML and text reports to `target/surefire-reports/`. The [test coverage matrix](test-coverage-matrix.md) names the tests behind the audit. Coverage here means verified behaviors from tests and source review.

## Requirements audit

| Area | Evidence |
| --- | --- |
| Java, Maven, and execution | Standard Maven directories, a Java 17 compiler release, and JUnit 5 as the test dependency. Source review found zero application entry points, menus, UI components, Scanner uses, System.out.println calls, or system clock reads. All date-dependent public operations accept an explicit LocalDate. |
| Model and collection design | Eight domain entities implement the required inheritance and composition. Private, typed collections hold state. Stream queries derive availability and active-loan counts. Loan snapshots are immutable. Activity history is exposed through an unmodifiable snapshot. |
| Single Responsibility | Loan represents lending dates and elapsed overdue days. Each borrowing strategy owns one policy. The two observer implementations separately maintain history and statistics. Library coordinates lending state. |
| Open/Closed | New LibraryItem subclasses can supply a loan period, Patron subclasses can inject a different policy, and new observers can register through the existing service API. |
| Liskov Substitution | The service accepts each tested item and patron subtype through its base type. Their loan periods and policies vary through the same contracts. |
| Interface Segregation | LibraryObserver has one event callback. BorrowingStrategy exposes only the limit and fine calculation needed by Patron. |
| Dependency Inversion | Patron receives the BorrowingStrategy abstraction in its constructor. Library dispatches events through LibraryObserver. |
| Strategy | Student and faculty limits and rates are delegated to their strategies. A separately injected policy is exercised in LoanTest. |
| Observer | Tests verify registration, removal, event payloads, committed state at notification time, callback isolation, and suppression of success events after rejected operations. |
| Lending and money | Loan periods, per-patron limits, date boundaries, one-time fine assessment, deterministic estimates, and full and partial BigDecimal payments are covered by the matrix. |
| State preservation | Validation occurs before mutation. Tests verify preservation of original registry entries, item availability, loan IDs, and fine balances after rejected operations. |
| Exceptions | All 11 concrete domain exceptions are triggered. A separate test catches a concrete exception through the abstract unchecked base. |
| UML | All 28 source types appear in the drawing. Inheritance and interface realization were checked against the declarations. Associations, multiplicities, and dependencies were reviewed against the fields and calls. The SVG was rendered from the PlantUML source, and the PNG was exported from that SVG at 9210 × 3636 pixels. |
| Documentation | README business rules, package descriptions, and test instructions were checked against the source and POM. Design notes identify the actual SOLID examples, both patterns, and the exception hierarchy. |

The library is scoped to in-memory, single-threaded use. Availability follows the order in which calls are applied. The tests check behavior through the public Java API.
