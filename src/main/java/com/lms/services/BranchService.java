package com.lms.services;

import com.lms.models.Book;
import com.lms.models.BookCopy;
import com.lms.models.Branch;
import com.lms.models.CopyStatus;
import com.lms.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Manages library branches and book copy transfers between them.
 * Part of the multi-branch optional extension.
 */
public class BranchService {

    private static final Logger logger = LoggerFactory.getLogger(BranchService.class);

    private final Map<String, Branch> branches = new HashMap<>();
    private final BookRepository bookRepository;

    public BranchService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public void addBranch(Branch branch) {
        branches.put(branch.getBranchId(), branch);
        logger.info("Branch added: [{}] at {}", branch.getName(), branch.getLocation());
    }

    public Optional<Branch> findById(String branchId) {
        return Optional.ofNullable(branches.get(branchId));
    }

    /**
     * Transfers a specific copy from its current branch to a target branch.
     * Only available (not borrowed) copies can be transferred.
     */
    public void transferCopy(String copyId, String fromIsbn, String targetBranchId) {
        Branch targetBranch = branches.get(targetBranchId);
        if (targetBranch == null) {
            throw new IllegalArgumentException("Target branch not found: " + targetBranchId);
        }

        Book book = bookRepository.findByIsbn(fromIsbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + fromIsbn));

        BookCopy copy = book.getCopies().stream()
                .filter(c -> c.getCopyId().equals(copyId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Copy not found: " + copyId));

        if (copy.getStatus() != CopyStatus.AVAILABLE) {
            throw new IllegalStateException(
                    "Copy [" + copyId + "] cannot be transferred — status: " + copy.getStatus());
        }

        String fromBranchName = copy.getBranch().getName();
        copy.transferTo(targetBranch);

        logger.info("Copy [{}] of [{}] transferred from [{}] to [{}]",
                copyId, book.getTitle(), fromBranchName, targetBranch.getName());
    }

    /**
     * Returns all available copies of a book at a specific branch.
     */
    public List<BookCopy> getAvailableCopiesAtBranch(String isbn, String branchId) {
        Branch branch = branches.get(branchId);
        if (branch == null) return List.of();

        return bookRepository.findByIsbn(isbn)
                .map(book -> book.getAvailableCopiesByBranch(branch))
                .orElse(List.of());
    }

    /**
     * Returns all copies across all books at a specific branch.
     */
    public List<BookCopy> getAllCopiesAtBranch(String branchId) {
        return bookRepository.findAll().stream()
                .flatMap(book -> book.getCopies().stream())
                .filter(copy -> copy.getBranch().getBranchId().equals(branchId))
                .collect(Collectors.toList());
    }

    public List<Branch> getAllBranches() {
        return List.copyOf(branches.values());
    }
}
