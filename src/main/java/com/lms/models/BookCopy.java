package com.lms.models;

public class BookCopy {

    private final String copyId;
    private final Book book;
    private CopyStatus status;
    private Branch branch;

    public BookCopy(String copyId, Book book, Branch branch) {
        this.copyId  = copyId;
        this.book    = book;
        this.branch  = branch;
        this.status  = CopyStatus.AVAILABLE;
    }

    /**
     * This method lives here because 'status' is BookCopy's own data.
     * No outsider should need to know what CopyStatus.AVAILABLE means —
     * they just ask the copy if it is available.
     */
    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    /**
     * Only BookCopy is allowed to change its own status.
     * Keeps status changes controlled and in one place.
     */
    public void updateStatus(CopyStatus status) {
        this.status = status;
    }

    /**
     * Transfers this copy to another branch.
     * Called by BranchService during a branch transfer operation.
     */
    public void transferTo(Branch targetBranch) {
        this.branch = targetBranch;
    }

    public String getCopyId()     { return copyId; }
    public Book getBook()         { return book; }
    public CopyStatus getStatus() { return status; }
    public Branch getBranch()     { return branch; }

    @Override
    public String toString() {
        return "BookCopy{copyId='" + copyId + "', book='" + book.getTitle()
                + "', status=" + status + ", branch='" + branch.getName() + "'}";
    }
}
