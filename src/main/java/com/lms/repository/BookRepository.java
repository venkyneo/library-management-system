package com.lms.repository;

import com.lms.models.Book;

import java.util.*;

public class BookRepository {

    private static BookRepository instance;
    private final Map<String, Book> books = new HashMap<>();

    private BookRepository() {}

    public static BookRepository getInstance() {
        if (instance == null) {
            instance = new BookRepository();
        }
        return instance;
    }

    public void add(Book book) {
        books.put(book.getIsbn(), book);
    }

    public void remove(String isbn) {
        books.remove(isbn);
    }

    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    public boolean existsByIsbn(String isbn) {
        return books.containsKey(isbn);
    }
}
