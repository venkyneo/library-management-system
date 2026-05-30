package com.lms.repository;

import com.lms.models.Patron;

import java.util.*;

// repository/PatronRepository.java
public class PatronRepository {

    private static PatronRepository instance;
    private final Map<String, Patron> patrons = new HashMap<>();

    private PatronRepository() {}

    public static PatronRepository getInstance() {
        if (instance == null) {
            instance = new PatronRepository();
        }
        return instance;
    }

    public void add(Patron patron) {
        patrons.put(patron.getPatronId(), patron);
    }

    public void update(Patron patron) {
        patrons.put(patron.getPatronId(), patron);
    }

    public Optional<Patron> findById(String patronId) {
        return Optional.ofNullable(patrons.get(patronId));
    }

    public List<Patron> findAll() {
        return new ArrayList<>(patrons.values());
    }

    public boolean existsById(String patronId) {
        return patrons.containsKey(patronId);
    }
}
