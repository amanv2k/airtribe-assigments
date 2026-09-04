package com.library.factory;

import com.library.model.Book;

/**
 * Factory for creating Book instances.
 * Centralises creation and validation so callers never call new Book(...) directly.
 */
public class BookFactory {

    private static final int MIN_PUBLICATION_YEAR = 1000;
    private static final int MAX_PUBLICATION_YEAR = 2100;

    private BookFactory() {}

    public static Book createBook(String title, String author, String isbn, int publicationYear) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Book title cannot be empty");
        }
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author name cannot be empty");
        }
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN cannot be empty");
        }
        if (publicationYear < MIN_PUBLICATION_YEAR || publicationYear > MAX_PUBLICATION_YEAR) {
            throw new IllegalArgumentException("Publication year seems invalid: " + publicationYear);
        }
        return new Book(title.trim(), author.trim(), isbn.trim(), publicationYear);
    }
}
