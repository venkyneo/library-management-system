package com.lms;

import com.lms.models.*;
import com.lms.observer.ReservationNotifier;
import com.lms.repository.BookRepository;
import com.lms.repository.LendingRepository;
import com.lms.repository.PatronRepository;
import com.lms.search.AuthorSearchStrategy;
import com.lms.search.GenreSearchStrategy;
import com.lms.search.IsbnSearchStrategy;
import com.lms.services.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        // ── Repositories (Singletons) ──────────────────────────────
        BookRepository bookRepo    = BookRepository.getInstance();
        PatronRepository patronRepo  = PatronRepository.getInstance();
        LendingRepository lendingRepo = LendingRepository.getInstance();

        // ── Services ───────────────────────────────────────────────
        ReservationService reservationService   = new ReservationService(patronRepo);
        LendingService lendingService       = new LendingService(bookRepo, patronRepo, lendingRepo, reservationService);
        BookService bookService          = new BookService(bookRepo);
        PatronService patronService        = new PatronService(patronRepo);
        BranchService branchService        = new BranchService(bookRepo);
        RecommendationService recommendationService = new RecommendationService(bookRepo);

        // ── Wire Observer ─────────────────────────────────────────
        ReservationNotifier notifier = new ReservationNotifier(reservationService);
        lendingService.addListener(notifier);

        // ─────────────────────────────────────────────────────────
        // 1. MULTI-BRANCH SETUP
        // ─────────────────────────────────────────────────────────
        printSection("1. BRANCH SETUP");

        Branch mainBranch  = new Branch("B001", "Main Branch",  "Kalyan West");
        Branch eastBranch  = new Branch("B002", "East Branch",  "Dombivli East");

        branchService.addBranch(mainBranch);
        branchService.addBranch(eastBranch);

        // ─────────────────────────────────────────────────────────
        // 2. BOOK MANAGEMENT
        // ─────────────────────────────────────────────────────────
        printSection("2. BOOK MANAGEMENT");

        Book cleanCode = new Book("978-0132350884", "Clean Code",
                "Robert Martin", Genre.TECHNOLOGY, 2008);
        Book effectiveJava = new Book("978-0134685991", "Effective Java",
                "Joshua Bloch", Genre.TECHNOLOGY, 2018);
        Book designPatterns = new Book("978-0201633610", "Design Patterns",
                "Gang of Four", Genre.TECHNOLOGY, 1994);
        Book sapiens = new Book("978-0062316097", "Sapiens",
                "Yuval Noah Harari", Genre.HISTORY, 2011);
        Book deepWork = new Book("978-1455586691", "Deep Work",
                "Cal Newport", Genre.NON_FICTION, 2016);

        bookService.addBook(cleanCode);
        bookService.addBook(effectiveJava);
        bookService.addBook(designPatterns);
        bookService.addBook(sapiens);
        bookService.addBook(deepWork);

        // Add copies to branches
        bookService.addCopyToBook("978-0132350884", "C001", mainBranch);
        bookService.addCopyToBook("978-0132350884", "C002", mainBranch);
        bookService.addCopyToBook("978-0134685991", "C003", mainBranch);
        bookService.addCopyToBook("978-0201633610", "C004", eastBranch);
        bookService.addCopyToBook("978-0062316097", "C005", mainBranch);
        bookService.addCopyToBook("978-1455586691", "C006", eastBranch);

        System.out.println("Total books in system: " + bookService.getAllBooks().size());
        System.out.println("Clean Code total copies: " + cleanCode.getTotalCopies());

        // ─────────────────────────────────────────────────────────
        // 3. PATRON MANAGEMENT
        // ─────────────────────────────────────────────────────────
        printSection("3. PATRON MANAGEMENT");

        Patron venky  = new Patron("P001", "Venky",  "venky@mail.com",  "9876500001");
        Patron ravi   = new Patron("P002", "Ravi",   "ravi@mail.com",   "9876500002");
        Patron anjali = new Patron("P003", "Anjali", "anjali@mail.com", "9876500003");

        patronService.registerPatron(venky);
        patronService.registerPatron(ravi);
        patronService.registerPatron(anjali);

        // Update patron info
        patronService.updatePatron("P001", "Venky Kumar", "venky.kumar@mail.com", "9876500001");
        System.out.println("Patron updated: " + venky.getName());

        // ─────────────────────────────────────────────────────────
        // 4. SEARCH — Strategy Pattern
        // ─────────────────────────────────────────────────────────
        printSection("4. SEARCH — STRATEGY PATTERN");

        // Search by title (default)
        List<Book> titleResults = bookService.search("Clean");
        System.out.println("Title search 'Clean': " + titleResults.size() + " result(s)");
        titleResults.forEach(b -> System.out.println("  → " + b.getTitle()));

        // Swap to author search
        bookService.setSearchStrategy(new AuthorSearchStrategy());
        List<Book> authorResults = bookService.search("Robert Martin");
        System.out.println("Author search 'Robert Martin': " + authorResults.size() + " result(s)");
        authorResults.forEach(b -> System.out.println("  → " + b.getTitle()));

        // Swap to ISBN search
        bookService.setSearchStrategy(new IsbnSearchStrategy());
        List<Book> isbnResults = bookService.search("978-0134685991");
        System.out.println("ISBN search: " + isbnResults.size() + " result(s)");
        isbnResults.forEach(b -> System.out.println("  → " + b.getTitle()));

        // Swap to genre search
        bookService.setSearchStrategy(new GenreSearchStrategy());
        List<Book> genreResults = bookService.search("TECHNOLOGY");
        System.out.println("Genre search 'TECHNOLOGY': " + genreResults.size() + " result(s)");
        genreResults.forEach(b -> System.out.println("  → " + b.getTitle()));

        // ─────────────────────────────────────────────────────────
        // 5. LENDING — CHECKOUT AND RETURN
        // ─────────────────────────────────────────────────────────
        printSection("5. CHECKOUT AND RETURN");

        LendingRecord record1 = lendingService.checkout("P001", "978-0132350884");
        LendingRecord record2 = lendingService.checkout("P001", "978-0134685991");
        LendingRecord record3 = lendingService.checkout("P002", "978-0062316097");  // Ravi borrows Sapiens

        System.out.println("Venky active borrows: " + venky.getActiveBorrowCount());
        System.out.println("Ravi active borrows: " + ravi.getActiveBorrowCount());
        System.out.println("Clean Code available copies: " + cleanCode.getAvailableCopies().size());

        // Return one book — Venky returns Effective Java
        lendingService.returnBook(record2.getRecordId());
        // Ravi returns Sapiens
        lendingService.returnBook(record3.getRecordId());
        System.out.println("After returns — Venky active borrows: " + venky.getActiveBorrowCount());

        // ─────────────────────────────────────────────────────────
        // 6. RESERVATION SYSTEM + OBSERVER NOTIFICATION
        // ─────────────────────────────────────────────────────────
        printSection("6. RESERVATION SYSTEM + OBSERVER");

        // Both copies of Clean Code are now borrowed — Ravi takes second copy
        LendingRecord record4 = lendingService.checkout("P002", "978-0132350884");
        System.out.println("Clean Code available copies: " + cleanCode.getAvailableCopies().size());

        // Anjali tries to reserve — no copies available
        Reservation reservation = reservationService.reserve("P003", cleanCode);
        System.out.println("Reservation created for Anjali: " + reservation.getReservationId());
        System.out.println("Queue size for Clean Code: " + reservationService.getQueueSize("978-0132350884"));

        // Venky returns — Observer fires → ReservationNotifier notifies Anjali
        System.out.println("\n-- Venky returns Clean Code --");
        lendingService.returnBook(record1.getRecordId());
        System.out.println("Anjali notified: " + reservation.isNotified());

        // Ravi also returns his copy
        lendingService.returnBook(record4.getRecordId());

        // ─────────────────────────────────────────────────────────
        // 7. MULTI-BRANCH — COPY TRANSFER
        // ─────────────────────────────────────────────────────────
        printSection("7. BRANCH TRANSFER");

        System.out.println("Copies at Main Branch before transfer: "
                + branchService.getAllCopiesAtBranch("B001").size());
        System.out.println("Copies at East Branch before transfer: "
                + branchService.getAllCopiesAtBranch("B002").size());

        // Transfer an available copy of Clean Code from Main to East
        branchService.transferCopy("C001", "978-0132350884", "B002");

        System.out.println("Copies at Main Branch after transfer: "
                + branchService.getAllCopiesAtBranch("B001").size());
        System.out.println("Copies at East Branch after transfer: "
                + branchService.getAllCopiesAtBranch("B002").size());

        // ─────────────────────────────────────────────────────────
        // 8. RECOMMENDATION SYSTEM
        // ─────────────────────────────────────────────────────────
        printSection("8. RECOMMENDATION SYSTEM");

        // Venky has borrowed Clean Code (TECHNOLOGY) and Effective Java (TECHNOLOGY)
        System.out.println("Venky's borrow history:");
        venky.getBorrowHistory().forEach(r ->
                System.out.println("  → " + r.getBookCopy().getBook().getTitle()
                        + " [" + r.getBookCopy().getBook().getGenre() + "]"));

        List<Book> recommendations = recommendationService.recommend(venky);
        System.out.println("\nRecommendations for Venky:");
        recommendations.forEach(b ->
                System.out.println("  → " + b.getTitle()
                        + " by " + b.getAuthor()
                        + " [" + b.getGenre() + "]"));

        // Ravi borrowed Sapiens (HISTORY) — should get different recommendations
        List<Book> raviRec = recommendationService.recommend(ravi);
        System.out.println("\nRecommendations for Ravi:");
        raviRec.forEach(b ->
                System.out.println("  → " + b.getTitle()
                        + " [" + b.getGenre() + "]"));

        printSection("ALL FEATURES DEMONSTRATED SUCCESSFULLY");
    }

    private static void printSection(String title) {
        System.out.println("\n" + "=".repeat(55));
        System.out.println("  " + title);
        System.out.println("=".repeat(55));
    }
}
