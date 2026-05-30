package com.lms.repository;

import com.lms.models.LendingRecord;
import com.lms.models.LendingStatus;

import java.util.*;
import java.util.stream.Collectors;

// repository/LendingRepository.java
public class LendingRepository {

    private static LendingRepository instance;
    private final Map<String, LendingRecord> records = new HashMap<>();

    private LendingRepository() {}

    public static LendingRepository getInstance() {
        if (instance == null) {
            instance = new LendingRepository();
        }
        return instance;
    }

    public void add(LendingRecord record) {
        records.put(record.getRecordId(), record);
    }

    public Optional<LendingRecord> findById(String recordId) {
        return Optional.ofNullable(records.get(recordId));
    }

    public List<LendingRecord> findActiveByPatron(String patronId) {
        return records.values().stream()
                .filter(r -> r.getPatron().getPatronId().equals(patronId))
                .filter(r -> r.getStatus() == LendingStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public List<LendingRecord> findAllByPatron(String patronId) {
        return records.values().stream()
                .filter(r -> r.getPatron().getPatronId().equals(patronId))
                .collect(Collectors.toList());
    }

    public List<LendingRecord> findAll() {
        return new ArrayList<>(records.values());
    }
}
