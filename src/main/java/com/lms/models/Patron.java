package com.lms.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// model/Patron.java
public class Patron {

    private final String patronId;
    private String name;
    private String email;
    private String phone;

    // currently checked-out records
    private final List<LendingRecord> activeBorrows = new ArrayList<>();

    // complete lifetime history including returned books
    private final List<LendingRecord> borrowHistory = new ArrayList<>();

    public Patron(String patronId, String name, String email, String phone) {
        this.patronId = patronId;
        this.name     = name;
        this.email    = email;
        this.phone    = phone;
    }

    /**
     * Called on checkout — adds to both active list and history.
     */
    public void addBorrowRecord(LendingRecord record) {
        activeBorrows.add(record);
        borrowHistory.add(record);
    }

    /**
     * Called on return — removes from active list only.
     * Record stays in history permanently.
     */
    public void closeBorrowRecord(LendingRecord record) {
        activeBorrows.remove(record);
    }

    public int getActiveBorrowCount() {
        return activeBorrows.size();
    }

    public boolean hasOverdueBooks() {
        return activeBorrows.stream().anyMatch(LendingRecord::isOverdue);
    }

    public String getPatronId()                         { return patronId; }
    public String getName()                             { return name; }
    public String getEmail()                            { return email; }
    public String getPhone()                            { return phone; }
    public List<LendingRecord> getActiveBorrows()       { return Collections.unmodifiableList(activeBorrows); }
    public List<LendingRecord> getBorrowHistory()       { return Collections.unmodifiableList(borrowHistory); }

    public void setName(String name)   { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return "Patron{id='" + patronId + "', name='" + name + "'}";
    }
}
