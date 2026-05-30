package com.lms.services;

import com.lms.models.Book;
import com.lms.models.BookCopy;
import com.lms.models.Branch;
import com.lms.repository.BookRepository;
import com.lms.search.SearchStrategy;
import com.lms.search.TitleSearchStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;


public class BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;
    private SearchStrategy searchStrategy;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
        this.searchStrategy = new TitleSearchStrategy();
    }

    /**
     * Swap the search algorithm at runtime — Strategy pattern.
     */
    public void setSearchStrategy(SearchStrategy strategy) {
        this.searchStrategy = strategy;
    }

    public void addBook(Book book) {
        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw new IllegalArgumentException("Book already exists with ISBN: " + book.getIsbn());
        }
        bookRepository.add(book);
        logger.info("Book added: [{}] isbn={}", book.getTitle(), book.getIsbn());
    }

    public void removeBook(String isbn) {
        bookRepository.findByIsbn(isbn).ifPresentOrElse(
                book -> {
                    bookRepository.remove(isbn);
                    logger.info("Book removed: isbn={}", isbn);
                },
                () -> logger.warn("Remove failed — book not found: isbn={}", isbn)
        );
    }

    public void updateBook(Book updatedBook) {
        if (!bookRepository.existsByIsbn(updatedBook.getIsbn())) {
            throw new IllegalArgumentException("Book not found: " + updatedBook.getIsbn());
        }
        bookRepository.add(updatedBook);
        logger.info("Book updated: isbn={}", updatedBook.getIsbn());
    }

    /**
     * Adds a physical copy of an existing book to a specific branch.
     */
    public void addCopyToBook(String isbn, String copyId, Branch branch) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + isbn));

        BookCopy copy = new BookCopy(copyId, book, branch);
        book.addCopy(copy);
        logger.info("Copy [{}] added to book [{}] at branch [{}]",
                copyId, book.getTitle(), branch.getName());
    }

    /**
     * Searches using the currently set strategy.
     */
    public List<Book> search(String query) {
        return searchStrategy.search(bookRepository.findAll(), query);
    }

    public Book findByIsbnOrThrow(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + isbn));
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
}
