package library;

import java.time.LocalDate;

/** The loan of a copy to a member. */
public class Loan {
    /** Loan duration in days. */
    public static final int DURATION_DAYS = 14;

    private final Member member;
    private final Copy copy;
    private final LocalDate startDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(Member member, Copy copy, LocalDate startDate) {
        this.member = member;
        this.copy = copy;
        this.startDate = startDate;
        this.dueDate = startDate.plusDays(DURATION_DAYS);
    }

    public Member getMember() { return member; }
    public Copy getCopy() { return copy; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    /** A loan is open until the copy is returned. */
    public boolean isOpen() { return returnDate == null; }

    /** An open loan is late when today is after the due date. */
    public boolean isLate(LocalDate today) {
        return isOpen() && today.isAfter(dueDate);
    }

    void close(LocalDate date) { this.returnDate = date; }

    @Override
    public String toString() {
        return member.getNumber() + " -> " + copy.getInventoryNumber() + " (due " + dueDate + ")";
    }
}
