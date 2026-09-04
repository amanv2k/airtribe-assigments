package com.library.service;

import com.library.exception.BookNotFoundException;
import com.library.model.Book;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Handles all book-related operations (add, remove, update, search).
 * Single Responsibility: only manages the book catalog, not lending.
 */
public class BookService implements BookCatalog {

    private static final Logger logger = Logger.getLogger(BookService.class.getName());

    // using HashMap so we can look up books by ISBN in O(1) time
    private Map<String, Book> bookCatalog;

    public BookService() {
        this.bookCatalog = new HashMap<>();
    }

    public void addBook(Book book) {
        if (bookCatalog.containsKey(book.getIsbn())) {
            logger.warning("Book with ISBN " + book.getIsbn() + " already exists in catalog");
            System.out.println("A book with this ISBN already exists.");
            return;
        }
        bookCatalog.put(book.getIsbn(), book);
        logger.info("Book added: " + book.getTitle());
    }

    public boolean removeBook(String isbn) {
        Book removed = bookCatalog.remove(isbn);
        if (removed == null) {
            throw new BookNotFoundException(isbn);
        }
        logger.info("Book removed: " + removed.getTitle());
        return true;
    }

    public Book findByIsbn(String isbn) {
        Book book = bookCatalog.get(isbn);
        if (book == null) {
            throw new BookNotFoundException(isbn);
        }
        return book;
    }

    public List<Book> findByTitle(String title) {
        List<Book> result = new ArrayList<>();
        for (Book book : bookCatalog.values()) {
            if (book.getTitle().toLowerCase().contains(title.toLowerCase())) {
                result.add(book);
            }
        }
        return result;
    }

    public List<Book> findByAuthor(String author) {
        List<Book> result = new ArrayList<>();
        for (Book book : bookCatalog.values()) {
            if (book.getAuthor().toLowerCase().contains(author.toLowerCase())) {
                result.add(book);
            }
        }
        return result;
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(bookCatalog.values());
    }

    public void updateBook(String isbn, String newTitle, String newAuthor, int newYear) {
        Book book = findByIsbn(isbn); // throws if not found
        book.setTitle(newTitle);
        book.setAuthor(newAuthor);
        book.setPublicationYear(newYear);
        logger.info("Book updated: " + isbn);
    }

    public boolean isbnExists(String isbn) {
        return bookCatalog.containsKey(isbn);
    }
}
