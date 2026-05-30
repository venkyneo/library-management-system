package com.lms.services;

import com.lms.models.Book;
import com.lms.models.Patron;
import com.lms.models.Reservation;
import com.lms.repository.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.*;

public class ReservationService {

    private static final Logger logger = LoggerFactory.getLogger(ReservationService.class);

    // ISBN → FIFO queue of reservations
    private final Map<String, Queue<Reservation>> reservationQueues = new HashMap<>();
    private final PatronRepository patronRepository;

    public ReservationService(PatronRepository patronRepository) {
        this.patronRepository = patronRepository;
    }

    public Reservation reserve(String patronId, Book book) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new IllegalArgumentException("Patron not found: " + patronId));

        // prevent duplicate reservations by same patron for same book
        Queue<Reservation> queue = reservationQueues
                .computeIfAbsent(book.getIsbn(), k -> new LinkedList<>());

        boolean alreadyReserved = queue.stream()
                .anyMatch(r -> r.getPatron().getPatronId().equals(patronId));
        if (alreadyReserved) {
            throw new IllegalStateException(
                    "Patron already has a reservation for: " + book.getTitle());
        }

        Reservation reservation = new Reservation(
                UUID.randomUUID().toString(), patron, book, LocalDate.now());
        queue.add(reservation);

        logger.info("Reservation created — patron=[{}] book=[{}] queue position={}",
                patron.getName(), book.getTitle(), queue.size());
        return reservation;
    }

    public void cancelReservation(String reservationId, String isbn) {
        Queue<Reservation> queue = reservationQueues.get(isbn);
        if (queue != null) {
            boolean removed = queue.removeIf(
                    r -> r.getReservationId().equals(reservationId));
            if (removed) {
                logger.info("Reservation cancelled: id={}", reservationId);
            }
        }
    }

    /**
     * Called by the Observer (ReservationNotifier) when a book is returned.
     * Peeks the next patron in the queue and marks them as notified.
     */
    public void notifyNextPatron(Book book) {
        Queue<Reservation> queue = reservationQueues.get(book.getIsbn());
        if (queue != null && !queue.isEmpty()) {
            Reservation next = queue.peek();
            next.markNotified();
            logger.info("Patron [{}] notified — [{}] is now available. Reservation id={}",
                    next.getPatron().getName(), book.getTitle(), next.getReservationId());
        } else {
            logger.info("No reservations waiting for: [{}]", book.getTitle());
        }
    }

    /**
     * Called after a notified patron completes checkout — removes from queue.
     */
    public void fulfillReservation(String isbn) {
        Queue<Reservation> queue = reservationQueues.get(isbn);
        if (queue != null && !queue.isEmpty()) {
            Reservation fulfilled = queue.poll();
            logger.info("Reservation fulfilled for patron [{}], book [{}]",
                    fulfilled.getPatron().getName(), fulfilled.getBook().getTitle());
        }
    }

    public boolean hasReservation(String isbn) {
        Queue<Reservation> queue = reservationQueues.get(isbn);
        return queue != null && !queue.isEmpty();
    }

    public int getQueueSize(String isbn) {
        Queue<Reservation> queue = reservationQueues.get(isbn);
        return queue == null ? 0 : queue.size();
    }
}
