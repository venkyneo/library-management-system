package com.lms.observer;

import com.lms.models.Book;
import com.lms.services.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ReservationNotifier implements BookEventListener {

    private static final Logger logger =
            LoggerFactory.getLogger(ReservationNotifier.class);

    private final ReservationService reservationService;

    public ReservationNotifier(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Override
    public void onBookReturned(Book book) {
        logger.info("Book returned: [{}] — checking reservations", book.getTitle());
        reservationService.notifyNextPatron(book);
    }
}
