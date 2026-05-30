package com.lms.models;

import java.time.LocalDate;

public class LendingRecord {

    private final String recordId;
    private final Patron patron;
    private final BookCopy bookCopy;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private LendingStatus status;

    public LendingRecord(String recordId, Patron patron, BookCopy bookCopy,
                         LocalDate checkoutDate, LocalDate dueDate) {
        this.recordId     = recordId;
        this.patron       = patron;
        this.bookCopy     = bookCopy;
        this.checkoutDate = checkoutDate;
        this.dueDate      = dueDate;
        this.status       = LendingStatus.ACTIVE;
    }

    /**
     * A record is overdue if it is still active and today is past the due date.
     */
    public boolean isOverdue() {
        return status == LendingStatus.ACTIVE
                && LocalDate.now().isAfter(dueDate);
    }

    /**
     * Closes this record when a book is returned.
     * Sets return date and updates status to RETURNED.
     */
    public void close(LocalDate returnDate) {
        this.returnDate = returnDate;
        this.status     = LendingStatus.RETURNED;
    }

    public String getRecordId()        { return recordId; }
    public Patron getPatron()          { return patron; }
    public BookCopy getBookCopy()      { return bookCopy; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate()      { return dueDate; }
    public LocalDate getReturnDate()   { return returnDate; }
    public LendingStatus getStatus()   { return status; }

    @Override
    public String toString() {
        return "LendingRecord{id='" + recordId
                + "', patron='" + patron.getName()
                + "', book='" + bookCopy.getBook().getTitle()
                + "', due=" + dueDate
                + ", status=" + status + "}";
    }
}
