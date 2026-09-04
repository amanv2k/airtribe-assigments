package com.library.service;

import com.library.model.Book;

import java.util.List;

/**
 * Abstraction for book catalog operations.
 * LendingService depends on this interface, not the concrete BookService,
 * satisfying the Dependency Inversion Principle.
 */
public interface BookCatalog {
    void addBook(Book book);
    boolean removeBook(String isbn);
    Book findByIsbn(String isbn);
    List<Book> findByTitle(String title);
    List<Book> findByAuthor(String author);
    List<Book> getAllBooks();
    void updateBook(String isbn, String newTitle, String newAuthor, int newYear);
    boolean isbnExists(String isbn);
}
