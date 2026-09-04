# Library Management System

A console-based Library Management System built in Java, demonstrating core OOP concepts, SOLID principles, and design patterns.

## Project Description

This system allows librarians to manage books and patrons, and handle the lending process. It supports:

- Adding, removing, updating, and searching books
- Managing patron (member) records and borrowing history
- Book checkout and return workflows
- Book reservation with notifications when a reserved book becomes available

No external database is used — all data is stored in-memory using Java collections.

## How to Compile and Run

**Requirements:** JDK 17 or higher

**Compile:**
```
javac -d out/production/LearnTrack src/com/library/**/*.java src/com/library/Main.java
```

Or compile everything at once:
```
find src -name "*.java" | xargs javac -d out/production/LearnTrack
```

**Run:**
```
java -cp out/production/LearnTrack com.library.Main
```

On Windows (PowerShell), compile with:
```
Get-ChildItem -Recurse -Filter "*.java" src | ForEach-Object { $_.FullName } | ForEach-Object { javac -d out\production\LearnTrack $_ }
java -cp out\production\LearnTrack com.library.Main
```

## Package Structure

```
src/
└── com/
    └── library/
        ├── Main.java                          # Entry point, console menu
        ├── model/
        │   ├── Book.java                      # Book entity
        │   ├── Patron.java                    # Patron (library member) entity
        │   └── LoanRecord.java               # Tracks a single checkout
        ├── service/
        │   ├── BookService.java              # Book catalog management
        │   ├── PatronService.java            # Patron management
        │   └── LendingService.java           # Checkout, return, reservation logic
        ├── observer/
        │   ├── LibraryObserver.java          # Observer interface
        │   ├── LibrarySubject.java           # Subject interface
        │   └── PatronNotificationObserver.java  # Notifies patron when book is available
        ├── factory/
        │   └── BookFactory.java             # Factory for creating Book instances
        └── exception/
            ├── BookNotFoundException.java
            ├── PatronNotFoundException.java
            └── BookNotAvailableException.java
```

## Design Patterns Used

### 1. Observer Pattern
Used in the reservation/notification system. When a patron reserves a checked-out book, they are registered as an observer (`LibraryObserver`). When the book is returned, `LendingService` (which implements `LibrarySubject`) notifies all waiting patrons automatically.

### 2. Factory Pattern
`BookFactory` centralises book creation. Instead of calling `new Book(...)` directly from multiple places, all creation goes through `BookFactory.createBook(...)` which also handles input validation. This makes it easy to add logic (like logging or additional validation) in one place later.

## OOP Concepts Demonstrated

- **Encapsulation** — all fields in `Book`, `Patron`, `LoanRecord` are private with getters/setters
- **Abstraction** — `LibraryObserver` and `LibrarySubject` are interfaces; services hide their internal data structures
- **Polymorphism** — `PatronNotificationObserver` implements `LibraryObserver`, allowing different observer types to be swapped in
- **Inheritance** — not used in this version (no shared base class needed given the domain), but the Observer and Factory interfaces provide the abstraction layer

## Class Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                        com.library                              │
└─────────────────────────────────────────────────────────────────┘

   <<interface>>              <<interface>>
   LibrarySubject             LibraryObserver
   ─────────────              ───────────────
   +addObserver()             +update(msg)
   +removeObserver()                ▲
   +notifyObservers()               │ implements
         ▲                          │
         │ implements    PatronNotificationObserver
         │               ─────────────────────────
   LendingService          -patronId: int
   ──────────────          -patronName: String
   -bookService            +update(msg)
   -patronService
   -allLoanRecords         
   -reservationQueue       
   -observersByIsbn        
   +checkoutBook()         
   +returnBook()           
   +reserveBook()          
   +getActiveLoans()       


   BookFactory             BookService            PatronService
   ───────────             ───────────            ─────────────
   +createBook()  ──────►  -bookCatalog: Map      -patrons: Map
   (Factory)               +addBook()             +addPatron()
                           +removeBook()          +removePatron()
                           +findByIsbn()          +findById()
                           +findByTitle()         +updatePatron()
                           +findByAuthor()
                           +updateBook()


   Book                    Patron                 LoanRecord
   ────                    ──────                 ──────────
   -title: String          -id: int               -isbn: String
   -author: String         -name: String          -patronId: int
   -isbn: String           -email: String         -checkoutDate
   -publicationYear: int   -borrowingHistory      -returnDate
   -available: boolean     +addToBorrowingHistory -returned: boolean
                                                  +markReturned()


   BookNotFoundException      PatronNotFoundException     BookNotAvailableException
   (RuntimeException)         (RuntimeException)          (RuntimeException)
```

## SOLID Principles

- **S** (Single Responsibility) — `BookService` only manages the catalog, `PatronService` only manages patrons, `LendingService` only handles loans
- **O** (Open/Closed) — new observer types can be added without changing `LendingService`
- **L** (Liskov Substitution) — any `LibraryObserver` implementation can be used interchangeably
- **I** (Interface Segregation) — `LibraryObserver` and `LibrarySubject` are small, focused interfaces
- **D** (Dependency Inversion) — `LendingService` depends on `BookService` and `PatronService` abstractions, not concrete data structures
