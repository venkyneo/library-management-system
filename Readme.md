# Library Management System

A Java-based Library Management System demonstrating OOP principles, SOLID design, and design patterns.

---

## Features

### Core
- Book and copy management (add, remove, update, search)
- Patron registration and profile management
- Book checkout and return with business rule validation
- Borrowing history tracking per patron

### Optional Extensions
- **Multi-branch support** — manage copies across branches, transfer copies between branches
- **Reservation system** — queue-based reservations with automatic notifications on return
- **Recommendation system** — personalised book suggestions based on borrowing history

---

## Project Structure

```
library-management-system/
├── pom.xml
└── src/main/
    ├── java/com/lms/
    │   ├── Main.java
    │   ├── models/
    │   │   ├── Genre.java
    │   │   ├── CopyStatus.java
    │   │   ├── LendingStatus.java
    │   │   ├── Book.java
    │   │   ├── BookCopy.java
    │   │   ├── Patron.java
    │   │   ├── LendingRecord.java
    │   │   ├── Reservation.java
    │   │   └── Branch.java
    │   ├── repository/
    │   │   ├── BookRepository.java
    │   │   ├── PatronRepository.java
    │   │   └── LendingRepository.java
    │   ├── search/
    │   │   ├── SearchStrategy.java
    │   │   ├── TitleSearchStrategy.java
    │   │   ├── AuthorSearchStrategy.java
    │   │   ├── IsbnSearchStrategy.java
    │   │   └── GenreSearchStrategy.java
    │   ├── observer/
    │   │   ├── BookEventListener.java
    │   │   └── ReservationNotifier.java
    │   ├── factory/
    │   │   └── LendingRecordFactory.java
    │   └── services/
    │       ├── BookService.java
    │       ├── PatronService.java
    │       ├── LendingService.java
    │       ├── ReservationService.java
    │       ├── BranchService.java
    │       └── RecommendationService.java
    └── resources/
        └── logback.xml
```

---

## How to Run

**Prerequisites:** Java 17+, Maven 3.6+

```bash
# Build
mvn clean package

# Run
java -jar target/library-management-system-1.0.0.jar
```

---

## Class Diagram

```mermaid
classDiagram
    direction TB

    class Book {
        -String isbn
        -String title
        -String author
        -Genre genre
        -int publicationYear
        -List~BookCopy~ copies
        +addCopy(BookCopy)
        +getAvailableCopies() List~BookCopy~
        +getAvailableCopiesByBranch(Branch) List~BookCopy~
        +getTotalCopies() int
    }

    class BookCopy {
        -String copyId
        -Book book
        -CopyStatus status
        -Branch branch
        +isAvailable() boolean
        +updateStatus(CopyStatus)
        +transferTo(Branch)
    }

    class Patron {
        -String patronId
        -String name
        -String email
        -String phone
        -List~LendingRecord~ activeBorrows
        -List~LendingRecord~ borrowHistory
        +addBorrowRecord(LendingRecord)
        +closeBorrowRecord(LendingRecord)
        +getActiveBorrowCount() int
        +hasOverdueBooks() boolean
    }

    class LendingRecord {
        -String recordId
        -Patron patron
        -BookCopy bookCopy
        -LocalDate checkoutDate
        -LocalDate dueDate
        -LocalDate returnDate
        -LendingStatus status
        +isOverdue() boolean
        +close(LocalDate)
    }

    class Reservation {
        -String reservationId
        -Patron patron
        -Book book
        -LocalDate reservedOn
        -boolean notified
        +markNotified()
    }

    class Branch {
        -String branchId
        -String name
        -String location
    }

    class BookRepository {
        -Map~String,Book~ books
        +add(Book)
        +remove(String)
        +findByIsbn(String) Optional~Book~
        +findAll() List~Book~
    }

    class PatronRepository {
        -Map~String,Patron~ patrons
        +add(Patron)
        +update(Patron)
        +findById(String) Optional~Patron~
    }

    class LendingRepository {
        -Map~String,LendingRecord~ records
        +add(LendingRecord)
        +findById(String) Optional~LendingRecord~
        +findActiveByPatron(String) List~LendingRecord~
    }

    class SearchStrategy {
        <<interface>>
        +search(List~Book~, String) List~Book~
    }

    class TitleSearchStrategy {
        +search(List~Book~, String) List~Book~
    }

    class AuthorSearchStrategy {
        +search(List~Book~, String) List~Book~
    }

    class IsbnSearchStrategy {
        +search(List~Book~, String) List~Book~
    }

    class GenreSearchStrategy {
        +search(List~Book~, String) List~Book~
    }

    class BookEventListener {
        <<interface>>
        +onBookReturned(Book)
    }

    class ReservationNotifier {
        +onBookReturned(Book)
    }

    class LendingRecordFactory {
        +create(Patron, BookCopy) LendingRecord$
    }

    class LendingService {
        -List~BookEventListener~ listeners
        +checkout(String, String) LendingRecord
        +returnBook(String)
        +addListener(BookEventListener)
        +getOverdueRecords() List~LendingRecord~
    }

    class BookService {
        -SearchStrategy searchStrategy
        +addBook(Book)
        +removeBook(String)
        +search(String) List~Book~
        +setSearchStrategy(SearchStrategy)
    }

    class ReservationService {
        -Map~String,Queue~ reservationQueues
        +reserve(String, Book) Reservation
        +notifyNextPatron(Book)
        +fulfillReservation(String)
    }

    class BranchService {
        -Map~String,Branch~ branches
        +addBranch(Branch)
        +transferCopy(String, String, String)
        +getAvailableCopiesAtBranch(String, String)
    }

    class RecommendationService {
        +recommend(Patron) List~Book~
    }

    Book "1" --> "*" BookCopy : has copies
    BookCopy "*" --> "1" Book : belongs to
    BookCopy "*" --> "1" Branch : located at
    LendingRecord "*" --> "1" Patron : borrowed by
    LendingRecord "*" --> "1" BookCopy : for copy
    Reservation "*" --> "1" Patron : reserved by
    Reservation "*" --> "1" Book : for title

    BookRepository --> Book
    PatronRepository --> Patron
    LendingRepository --> LendingRecord

    SearchStrategy <|.. TitleSearchStrategy
    SearchStrategy <|.. AuthorSearchStrategy
    SearchStrategy <|.. IsbnSearchStrategy
    SearchStrategy <|.. GenreSearchStrategy

    BookEventListener <|.. ReservationNotifier
    ReservationNotifier --> ReservationService

    BookService --> BookRepository
    BookService --> SearchStrategy
    LendingService --> BookRepository
    LendingService --> PatronRepository
    LendingService --> LendingRepository
    LendingService --> ReservationService
    LendingService --> BookEventListener
    ReservationService --> PatronRepository
    BranchService --> BookRepository
    RecommendationService --> BookRepository
    LendingRecordFactory ..> LendingRecord : creates
```

---

## OOP Concepts Applied

| Concept | Where |
|---|---|
| **Encapsulation** | `Book.copies` is private — accessed only through controlled methods. `BookCopy.status` is private — only `updateStatus()` can change it. |
| **Abstraction** | `SearchStrategy` and `BookEventListener` are interfaces — callers depend on the interface, not the implementation. |
| **Inheritance** | All search strategies implement `SearchStrategy`. `ReservationNotifier` implements `BookEventListener`. |
| **Polymorphism** | `bookService.search()` behaves differently depending on which `SearchStrategy` is set at runtime. |

---

## SOLID Principles Applied

| Principle | How |
|---|---|
| **Single Responsibility** | Each class has one job — `Book` owns its copies, `LendingService` coordinates lending, `BookRepository` stores books. |
| **Open/Closed** | Adding a new search type (e.g. `PublicationYearSearchStrategy`) requires only a new class — no existing code changes. |
| **Liskov Substitution** | Any `SearchStrategy` implementation can replace another without breaking `BookService`. |
| **Interface Segregation** | `BookEventListener` is a focused single-method interface — listeners implement only what they need. |
| **Dependency Inversion** | `LendingService` depends on the `BookEventListener` interface, not on `ReservationNotifier` directly. |

---

## Design Patterns Used

| Pattern | Class | Purpose |
|---|---|---|
| **Singleton** | `BookRepository`, `PatronRepository`, `LendingRepository` | One shared storage instance per repository across the app |
| **Strategy** | `SearchStrategy` + implementations | Swap search algorithm at runtime without changing `BookService` |
| **Observer** | `BookEventListener`, `ReservationNotifier`, `LendingService` | Notify reservation queue when a book is returned, without `LendingService` knowing about reservations |
| **Factory** | `LendingRecordFactory` | Centralise `LendingRecord` creation — `recordId`, `checkoutDate`, `dueDate` computed in one place |

---

## Business Rules

- A patron cannot checkout if they have overdue books
- A patron cannot hold more than 5 books simultaneously
- A copy must be `AVAILABLE` to be checked out or transferred
- Only the first patron in the reservation queue is notified when a copy becomes available
- Reservations are placed against a book title, not a specific copy
- `isbn` on a Book is immutable once set
- Lending records are never deleted — they form permanent borrowing history

---

## Logging

All important events are logged using SLF4J + Logback:
- Book and patron additions
- Checkout and return events
- Reservation creation and notifications
- Branch transfers
- Recommendation generation

Logs are written to both the console and `library.log` in the project root.
