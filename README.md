# Library Management System

**Kardelen Yaren İlhan**  
Istanbul Arel University · Computer Engineering  
Advanced Object-Oriented Programming · Final Project, Assignment 3

This Java 17 project models an in-memory lending library. It supports cataloging items, registering patrons, lending and returning items, estimating overdue fines, and paying outstanding balances. JUnit 5 tests demonstrate the system through the public Java API.

## Requirements and tests

Install JDK 17 and Maven 3.6.3 or newer. From the project root, run:

```bash
mvn clean test
```

Maven writes individual test reports under `target/surefire-reports/`. See the [final audit and test results](docs/test-results.md) and the [test coverage matrix](docs/test-coverage-matrix.md).

## Lending rules

| Item | Loan period |
| --- | --- |
| Book | 14 days |
| DVD | 7 days |
| Magazine | 3 days |

| Patron | Maximum active loans | Fine per overdue day |
| --- | --- | --- |
| Student | 3 | 5 TRY |
| Faculty | 5 | 2 TRY |

- Item IDs are unique across the catalog. Patron IDs are unique across the patron registry.
- A registered patron can borrow an available registered item up to their active-loan limit.
- The due date is the borrowing date plus the loan period. Returning on or before the due date costs zero. The first overdue day is the day after the due date.
- A return closes the loan, releases the item, and adds any overdue fine to the patron's balance once. A return date must be on or after the borrowing date.
- Fine estimates use a supplied date and leave the balance unchanged. For a closed loan, the estimate stops accruing on the return date.
- A patron can pay any positive amount up to their outstanding balance. Fine amounts use `BigDecimal` and are denominated in TRY.

## Design and packages

| Package | Responsibility |
| --- | --- |
| `com.arel.library.model` | Library items, patrons, and immutable loan snapshots |
| `com.arel.library.service` | Catalog, registration, loans, balances, and event delivery |
| `com.arel.library.strategy` | Student and faculty policies through the Strategy pattern |
| `com.arel.library.observer` | Library events, activity history, and statistics through the Observer pattern |
| `com.arel.library.exception` | Unchecked domain errors with descriptive messages |

Tests mirror the production package layout under `src/test/java`. See [Design notes](docs/design-notes.md) and the class diagram in [PlantUML](docs/class-diagram.puml), [SVG](docs/class-diagram.svg), and [PNG](docs/class-diagram.png).

## Scope

Each `Library` instance starts empty and keeps its state in memory. Use it from a single thread. Dates are supplied by callers, and availability and active-loan limits reflect the order in which operations are applied. Observer callbacks run synchronously after successful operations. Custom callbacks should consume events or query the library.
