package com.lms.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Book {

    private final String isbn;
    private String title;
    private String author;
    private Genre genre;
    private int publicationYear;
    private final List<BookCopy> copies = new ArrayList<>();

    public Book(String isbn, String title, String author,
                Genre genre, int publicationYear) {
        this.isbn            = isbn;
        this.title           = title;
        this.author          = author;
        this.genre           = genre;
        this.publicationYear = publicationYear;
    }

    /**
     * Adds a physical copy to this book title.
     * Validation lives here because Book owns the copies list.
     */
    public void addCopy(BookCopy copy) {
        boolean duplicate = copies.stream()
                .anyMatch(c -> c.getCopyId().equals(copy.getCopyId()));
        if (duplicate) {
            throw new IllegalArgumentException(
                    "Copy with id '" + copy.getCopyId() + "' already exists for book: " + isbn);
        }
        copies.add(copy);
    }

    /**
     * Returns all copies that are currently available across all branches.
     * Filtering logic lives here because copies list lives here.
     */
    public List<BookCopy> getAvailableCopies() {
        return copies.stream()
                .filter(BookCopy::isAvailable)
                .collect(Collectors.toList());
    }

    /**
     * Returns all copies available at a specific branch.
     * Part of multi-branch support.
     */
    public List<BookCopy> getAvailableCopiesByBranch(Branch branch) {
        return copies.stream()
                .filter(BookCopy::isAvailable)
                .filter(c -> c.getBranch().getBranchId().equals(branch.getBranchId()))
                .collect(Collectors.toList());
    }

    public int getTotalCopies() {
        return copies.size();
    }

    // Immutable — no setter for isbn
    public String getIsbn()           { return isbn; }
    public String getTitle()          { return title; }
    public String getAuthor()         { return author; }
    public Genre getGenre()           { return genre; }
    public int getPublicationYear()   { return publicationYear; }

    // Unmodifiable view — callers cannot manipulate the internal list directly
    public List<BookCopy> getCopies() { return Collections.unmodifiableList(copies); }

    public void setTitle(String title)          { this.title = title; }
    public void setAuthor(String author)        { this.author = author; }
    public void setGenre(Genre genre)           { this.genre = genre; }
    public void setPublicationYear(int year)    { this.publicationYear = year; }

    @Override
    public String toString() {
        return "Book{isbn='" + isbn + "', title='" + title + "', author='" + author + "'}";
    }
}