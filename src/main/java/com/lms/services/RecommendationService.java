package com.lms.services;

import com.lms.models.Book;
import com.lms.models.Genre;
import com.lms.models.LendingRecord;
import com.lms.models.Patron;
import com.lms.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

public class RecommendationService {

    private static final Logger logger = LoggerFactory.getLogger(RecommendationService.class);
    private static final int MAX_RECOMMENDATIONS = 5;

    private final BookRepository bookRepository;

    public RecommendationService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * Returns up to 5 book recommendations for the patron.
     *
     * Priority:
     * 1. Books by favourite authors (authors patron has borrowed most)
     * 2. Books in favourite genres (genres patron reads most)
     * 3. Excludes books already borrowed by the patron
     */
    public List<Book> recommend(Patron patron) {
        List<LendingRecord> history = patron.getBorrowHistory();

        if (history.isEmpty()) {
            logger.info("No borrow history for patron [{}] — returning popular books",
                    patron.getName());
            return getDefaultRecommendations();
        }

        // collect ISBNs already borrowed — to exclude from recommendations
        Set<String> alreadyBorrowed = history.stream()
                .map(r -> r.getBookCopy().getBook().getIsbn())
                .collect(Collectors.toSet());

        // count genre frequency
        Map<Genre, Integer> genreFrequency = new HashMap<>();
        for (LendingRecord record : history) {
            Genre genre = record.getBookCopy().getBook().getGenre();
            genreFrequency.merge(genre, 1, Integer::sum);
        }

        // count author frequency
        Map<String, Integer> authorFrequency = new HashMap<>();
        for (LendingRecord record : history) {
            String author = record.getBookCopy().getBook().getAuthor();
            authorFrequency.merge(author, 1, Integer::sum);
        }

        // favourite genre — most frequently borrowed
        Genre favouriteGenre = genreFrequency.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        // favourite author
        String favouriteAuthor = authorFrequency.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        logger.info("Recommendations for [{}] — favourite genre: {}, favourite author: {}",
                patron.getName(), favouriteGenre, favouriteAuthor);

        List<Book> allBooks = bookRepository.findAll();

        // score each book — higher score = better recommendation
        Map<Book, Integer> scores = new HashMap<>();
        for (Book book : allBooks) {
            if (alreadyBorrowed.contains(book.getIsbn())) continue;

            int score = 0;
            if (book.getAuthor().equals(favouriteAuthor)) score += 3;
            if (book.getGenre() == favouriteGenre) score += 2;
            // bonus for any other genre the patron has read
            if (genreFrequency.containsKey(book.getGenre())) score += 1;

            if (score > 0) scores.put(book, score);
        }

        List<Book> recommendations = scores.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .map(Map.Entry::getKey)
                .limit(MAX_RECOMMENDATIONS)
                .collect(Collectors.toList());

        logger.info("Generated {} recommendations for patron [{}]",
                recommendations.size(), patron.getName());

        return recommendations.isEmpty() ? getDefaultRecommendations() : recommendations;
    }

    /**
     * Fallback for patrons with no history — returns first available books.
     */
    private List<Book> getDefaultRecommendations() {
        return bookRepository.findAll().stream()
                .limit(MAX_RECOMMENDATIONS)
                .collect(Collectors.toList());
    }
}
