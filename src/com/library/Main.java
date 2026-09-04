package com.library;

import com.library.exception.BookNotFoundException;
import com.library.exception.BookNotAvailableException;
import com.library.exception.PatronNotFoundException;
import com.library.factory.BookFactory;
import com.library.model.Book;
import com.library.model.LoanRecord;
import com.library.model.Patron;
import com.library.service.BookCatalog;
import com.library.service.BookService;
import com.library.service.LendingService;
import com.library.service.PatronRegistry;
import com.library.service.PatronService;

import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

public class Main {

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    // Declared as interfaces — Main depends on abstractions, not concretions (DIP).
    private static BookCatalog bookService = new BookService();
    private static PatronRegistry patronService = new PatronService();
    private static LendingService lendingService = new LendingService(bookService, patronService);
    private static Scanner scanner;

    public static void main(String[] args) {
        System.out.println("=== Library Management System ===");
        loadSampleData();

        // try-with-resources ensures the scanner is always closed, even on exception.
        try (Scanner sc = new Scanner(System.in)) {
            scanner = sc;
            boolean running = true;
            while (running) {
                printMainMenu();
                int choice = readInt("Enter choice: ");
                try {
                    switch (choice) {
                        case 1 -> handleBookMenu();
                        case 2 -> handlePatronMenu();
                        case 3 -> handleLendingMenu();
                        case 4 -> viewInventory();
                        case 0 -> {
                            System.out.println("Goodbye!");
                            running = false;
                        }
                        default -> System.out.println("Invalid option, try again.");
                    }
                } catch (BookNotFoundException | PatronNotFoundException | BookNotAvailableException e) {
                    System.out.println("Error: " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid input: " + e.getMessage());
                }
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Book Management");
        System.out.println("2. Patron Management");
        System.out.println("3. Lending");
        System.out.println("4. View Inventory");
        System.out.println("0. Exit");
    }

    // ---- Book Menu ----

    private static void handleBookMenu() {
        System.out.println("\n-- Book Management --");
        System.out.println("1. Add book");
        System.out.println("2. Remove book");
        System.out.println("3. Update book");
        System.out.println("4. Search by title");
        System.out.println("5. Search by author");
        System.out.println("6. Search by ISBN");
        System.out.println("7. List all books");

        int choice = readInt("Choice: ");
        switch (choice) {
            case 1 -> addBook();
            case 2 -> removeBook();
            case 3 -> updateBook();
            case 4 -> searchByTitle();
            case 5 -> searchByAuthor();
            case 6 -> searchByIsbn();
            case 7 -> listAllBooks();
            default -> System.out.println("Invalid option.");
        }
    }

    private static void addBook() {
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        int year = readInt("Publication year: ");

        Book book = BookFactory.createBook(title, author, isbn, year);
        bookService.addBook(book);
        System.out.println("Book added successfully.");
    }

    private static void removeBook() {
        System.out.print("ISBN of book to remove: ");
        String isbn = scanner.nextLine();

        if (lendingService.isBookCheckedOut(isbn)) {
            System.out.println("Cannot remove: this book is currently checked out. Return it first.");
            return;
        }

        bookService.removeBook(isbn);
        System.out.println("Book removed.");
    }

    private static void updateBook() {
        System.out.print("ISBN of book to update: ");
        String isbn = scanner.nextLine();
        System.out.print("New title: ");
        String title = scanner.nextLine();
        System.out.print("New author: ");
        String author = scanner.nextLine();
        int year = readInt("New publication year: ");
        bookService.updateBook(isbn, title, author, year);
        System.out.println("Book updated.");
    }

    private static void searchByTitle() {
        System.out.print("Search title: ");
        String title = scanner.nextLine();
        printBooks(bookService.findByTitle(title));
    }

    private static void searchByAuthor() {
        System.out.print("Search author: ");
        String author = scanner.nextLine();
        printBooks(bookService.findByAuthor(author));
    }

    private static void searchByIsbn() {
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        System.out.println(bookService.findByIsbn(isbn));
    }

    private static void listAllBooks() {
        printBooks(bookService.getAllBooks());
    }

    // ---- Patron Menu ----

    private static void handlePatronMenu() {
        System.out.println("\n-- Patron Management --");
        System.out.println("1. Add patron");
        System.out.println("2. Remove patron");
        System.out.println("3. Update patron");
        System.out.println("4. View patron details");
        System.out.println("5. Search patrons by name");
        System.out.println("6. List all patrons");

        int choice = readInt("Choice: ");
        switch (choice) {
            case 1 -> addPatron();
            case 2 -> removePatron();
            case 3 -> updatePatron();
            case 4 -> viewPatron();
            case 5 -> searchPatronsByName();
            case 6 -> listAllPatrons();
            default -> System.out.println("Invalid option.");
        }
    }

    private static void addPatron() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        Patron patron = patronService.addPatron(name, email);
        System.out.println("Patron added with ID: " + patron.getId());
    }

    private static void removePatron() {
        int id = readInt("Patron ID to remove: ");

        if (lendingService.hasActiveLoans(id)) {
            System.out.println("Cannot remove: this patron has books currently checked out. Return them first.");
            return;
        }

        patronService.removePatron(id);
        System.out.println("Patron removed.");
    }

    private static void updatePatron() {
        int id = readInt("Patron ID: ");
        System.out.print("New name: ");
        String name = scanner.nextLine();
        System.out.print("New email: ");
        String email = scanner.nextLine();
        patronService.updatePatron(id, name, email);
        System.out.println("Patron updated.");
    }

    private static void viewPatron() {
        int id = readInt("Patron ID: ");
        Patron patron = patronService.findById(id);
        System.out.println(patron);
        System.out.println("Borrowing history (ISBNs): " + patron.getBorrowingHistory());
    }

    private static void searchPatronsByName() {
        System.out.print("Search name: ");
        String name = scanner.nextLine();
        List<Patron> results = patronService.findByName(name);
        if (results.isEmpty()) {
            System.out.println("No patrons found.");
            return;
        }
        for (Patron p : results) {
            System.out.println(p);
        }
    }

    private static void listAllPatrons() {
        List<Patron> patrons = patronService.getAllPatrons();
        if (patrons.isEmpty()) {
            System.out.println("No patrons registered.");
            return;
        }
        for (Patron p : patrons) {
            System.out.println(p);
        }
    }

    // ---- Lending Menu ----

    private static void handleLendingMenu() {
        System.out.println("\n-- Lending --");
        System.out.println("1. Checkout book");
        System.out.println("2. Return book");
        System.out.println("3. Reserve book");
        System.out.println("4. View active loans");
        System.out.println("5. View patron loan history");

        int choice = readInt("Choice: ");
        switch (choice) {
            case 1 -> checkout();
            case 2 -> returnBook();
            case 3 -> reserve();
            case 4 -> viewActiveLoans();
            case 5 -> viewPatronHistory();
            default -> System.out.println("Invalid option.");
        }
    }

    private static void checkout() {
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        int patronId = readInt("Patron ID: ");
        lendingService.checkoutBook(isbn, patronId);
    }

    private static void returnBook() {
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        int patronId = readInt("Patron ID: ");
        lendingService.returnBook(isbn, patronId);
    }

    private static void reserve() {
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        int patronId = readInt("Patron ID: ");
        lendingService.reserveBook(isbn, patronId);
    }

    private static void viewActiveLoans() {
        List<LoanRecord> loans = lendingService.getActiveLoans();
        if (loans.isEmpty()) {
            System.out.println("No active loans.");
            return;
        }
        for (LoanRecord loan : loans) {
            System.out.println(loan);
        }
    }

    private static void viewPatronHistory() {
        int patronId = readInt("Patron ID: ");
        List<LoanRecord> history = lendingService.getLoanHistoryForPatron(patronId);
        if (history.isEmpty()) {
            System.out.println("No loan history for this patron.");
            return;
        }
        for (LoanRecord record : history) {
            System.out.println(record);
        }
    }

    // ---- Inventory ----

    private static void viewInventory() {
        List<Book> all = bookService.getAllBooks();
        long available = all.stream().filter(Book::isAvailable).count();
        long checkedOut = all.size() - available;

        System.out.println("\n-- Inventory Summary --");
        System.out.println("Total books:  " + all.size());
        System.out.println("Available:    " + available);
        System.out.println("Checked out:  " + checkedOut);
        System.out.println("Active loans: " + lendingService.getActiveLoans().size());
    }

    // ---- Helpers ----

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a number: ");
            }
        }
    }

    private static void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }
        for (Book book : books) {
            System.out.println(book);
        }
    }

    private static void loadSampleData() {
        bookService.addBook(BookFactory.createBook("Clean Code", "Robert C. Martin", "978-0132350884", 2008));
        bookService.addBook(BookFactory.createBook("Effective Java", "Joshua Bloch", "978-0134685991", 2018));
        bookService.addBook(BookFactory.createBook("Head First Design Patterns", "Eric Freeman", "978-0596007126", 2004));

        patronService.addPatron("Alice Johnson", "alice@example.com");
        patronService.addPatron("Bob Smith", "bob@example.com");

        logger.info("Sample data loaded.");
    }
}
