package com.lms.factory;

import com.lms.models.BookCopy;
import com.lms.models.LendingRecord;
import com.lms.models.Patron;

import java.time.LocalDate;
import java.util.UUID;

public class LendingRecordFactory {

    private static final int LOAN_PERIOD_DAYS = 14;

    public static LendingRecord create(Patron patron, BookCopy bookCopy) {
        String recordId     = UUID.randomUUID().toString();
        LocalDate today     = LocalDate.now();
        LocalDate dueDate   = today.plusDays(LOAN_PERIOD_DAYS);

        return new LendingRecord(recordId, patron, bookCopy, today, dueDate);
    }
}
