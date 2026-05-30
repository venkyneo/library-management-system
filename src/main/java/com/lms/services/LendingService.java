package com.lms.services;

import com.lms.factory.LendingRecordFactory;
import com.lms.models.*;
import com.lms.observer.BookEventListener;
import com.lms.repository.BookRepository;
import com.lms.repository.LendingRepository;
import com.lms.repository.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LendingService {

    private static final Logger logger = LoggerFactory.getLogger(LendingService.class);
    private static final int MAX_BORROWS = 5;

    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final LendingRepository lendingRepository;
    private final ReservationService reservationService;
    private final List<BookEventListener> listeners = new ArrayList<>();

    public LendingService(BookRepository bookRepository,
                          PatronRepository patronRepository,
                          LendingRepository lendingRepository,
                          ReservationService reservationService) {
        this.bookRepository    = bookRepository;
        this.patronRepository  = patronRepository;
        this.lendingRepository = lendingRepository;
        this.reservationService = reservationService;
    }

    /**
     * Register an Observer listener.
     */
    public void addListener(BookEventListener listener) {
        listeners.add(listener);
    }

    /**
     * Checkout flow:
     * 1. Validate patron and book exist
     * 2. Validate patron has no overdue books and is under borrow limit
     * 3. Find an available copy
     * 4. Create LendingRecord via Factory
     * 5. Update all state
     */
    public LendingRecord checkout(String patronId, String isbn) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Patron not found: " + patronId));

        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Book not found: " + isbn));

        if (patron.hasOverdueBooks()) {
            throw new IllegalStateException(
                    "Patron [" + patron.getName() + "] has overdue books — checkout blocked");
        }

        if (patron.getActiveBorrowCount() >= MAX_BORROWS) {
            throw new IllegalStateException(
                    "Patron has reached the maximum borrow limit of " + MAX_BORROWS);
        }

        BookCopy availableCopy = book.getAvailableCopies()
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No available copies for: [" + book.getTitle() + "]. "
                                + "Queue size: " + reservationService.getQueueSize(isbn)));

        // Factory creates the record — all date/id logic lives there
        LendingRecord record = LendingRecordFactory.create(patron, availableCopy);

        availableCopy.updateStatus(CopyStatus.BORROWED);
        patron.addBorrowRecord(record);
        lendingRepository.add(record);

        // if this patron had a reservation, fulfil it
        if (reservationService.hasReservation(isbn)) {
            reservationService.fulfillReservation(isbn);
        }

        logger.info("Checkout — patron=[{}] copy=[{}] book=[{}] due={}",
                patron.getName(), availableCopy.getCopyId(),
                book.getTitle(), record.getDueDate());

        return record;
    }

    /**
     * Return flow:
     * 1. Find the lending record
     * 2. Close the record
     * 3. Update copy status back to AVAILABLE
     * 4. Remove from patron's active list
     * 5. Fire Observer event to notify listeners (reservation system)
     */
    public void returnBook(String recordId) {
        LendingRecord record = lendingRepository.findById(recordId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Lending record not found: " + recordId));

        if (record.getStatus() == LendingStatus.RETURNED) {
            throw new IllegalStateException("Book already returned for record: " + recordId);
        }

        record.close(LocalDate.now());
        record.getBookCopy().updateStatus(CopyStatus.AVAILABLE);
        record.getPatron().closeBorrowRecord(record);

        logger.info("Return — patron=[{}] copy=[{}] book=[{}]",
                record.getPatron().getName(),
                record.getBookCopy().getCopyId(),
                record.getBookCopy().getBook().getTitle());

        // Observer — fire event to all registered listeners
        listeners.forEach(l -> l.onBookReturned(record.getBookCopy().getBook()));
    }

    public List<LendingRecord> getActiveBorrows(String patronId) {
        return lendingRepository.findActiveByPatron(patronId);
    }

    public List<LendingRecord> getOverdueRecords() {
        return lendingRepository.findAll().stream()
                .filter(LendingRecord::isOverdue)
                .collect(Collectors.toList());
    }

    public List<LendingRecord> getBorrowHistory(String patronId) {
        return lendingRepository.findAllByPatron(patronId);
    }
}
