package com.lms.search;

import com.lms.models.Book;
import com.lms.models.Genre;

import java.util.List;
import java.util.stream.Collectors;

public class GenreSearchStrategy implements SearchStrategy {

    @Override
    public List<Book> search(List<Book> books, String query) {
        try {
            Genre genre = Genre.valueOf(query.toUpperCase());
            return books.stream()
                    .filter(b -> b.getGenre() == genre)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }
}
