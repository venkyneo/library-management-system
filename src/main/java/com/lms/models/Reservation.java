package com.lms.models;

import java.time.LocalDate;

// model/Reservation.java
public class Reservation {

    private final String reservationId;
    private final Patron patron;
    private final Book book;
    private final LocalDate reservedOn;
    private boolean notified;

    public Reservation(String reservationId, Patron patron,
                       Book book, LocalDate reservedOn) {
        this.reservationId = reservationId;
        this.patron        = patron;
        this.book          = book;
        this.reservedOn    = reservedOn;
        this.notified      = false;
    }

    /**
     * Called by the notification system when a copy of this book becomes available.
     */
    public void markNotified() {
        this.notified = true;
    }

    public String getReservationId() { return reservationId; }
    public Patron getPatron()        { return patron; }
    public Book getBook()            { return book; }
    public LocalDate getReservedOn() { return reservedOn; }
    public boolean isNotified()      { return notified; }

    @Override
    public String toString() {
        return "Reservation{id='" + reservationId
                + "', patron='" + patron.getName()
                + "', book='" + book.getTitle()
                + "', reservedOn=" + reservedOn + "}";
    }
}
