package com.lms.observer;

import com.lms.models.Book;

public interface BookEventListener {
    void onBookReturned(Book book);
}
