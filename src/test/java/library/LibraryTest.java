package library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LibraryTest {
    private static final String ISBN = "978-0-00-000001-1";
    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);
    private Library library;

    @BeforeEach
    void setUp() {
        library = new Library();
        library.addBook(new Book(ISBN, "Software Engineering", 2016));
        library.addCopy(ISBN, "C-001");
        library.registerMember(new Member("M-01", "First member"));
    }

    @Test
    void lendingMakesTheCopyUnavailable() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(library.findCopy("C-001").isAvailable());
        assertEquals(DAY.plusDays(14), loan.getDueDate());
    }

    @Test
    void booksWithTheSameIsbnAreEqual() {
        assertEquals(new Book(ISBN, "Other title", 1999), new Book(ISBN, "Software Engineering", 2016));
        assertNotEquals(new Book("978-0-00-000002-8", "Software Engineering", 2016),
                new Book(ISBN, "Software Engineering", 2016));
    }

    @Test
    void aNewLoanIsOpenAndNotLate() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertTrue(loan.isOpen());
        assertFalse(loan.isLate(DAY.plusDays(14)));
    }

    @Test
    void anOpenLoanIsLateAfterTheDueDate() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertTrue(loan.isLate(DAY.plusDays(15)));
    }

    @Test
    void lendingAnUnknownMemberIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> library.lend("M-99", "C-001", DAY));
    }

    @Test
    void lendingAnUnknownCopyIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> library.lend("M-01", "C-999", DAY));
    }

    @Test
    void aCopyThatIsNotAvailableCannotBeLent() {
        library.registerMember(new Member("M-02", "Second member"));
        library.lend("M-01", "C-001", DAY);
        assertThrows(IllegalStateException.class, () -> library.lend("M-02", "C-001", DAY));
    }

    @Test
    void aMemberCannotHaveMoreThanFiveLoans() {
        for (int i = 2; i <= 6; i++) {
            library.addCopy(ISBN, "C-00" + i);
        }
        for (int i = 1; i <= 5; i++) {
            library.lend("M-01", "C-00" + i, DAY);
        }
        assertEquals(5, library.countOpenLoans("M-01"));
        assertThrows(IllegalStateException.class, () -> library.lend("M-01", "C-006", DAY));
    }

    @Test
    void returningACopyMakesItAvailableAndClosesTheLoan() {
        library.lend("M-01", "C-001", DAY);
        Loan loan = library.returnCopy("C-001", DAY.plusDays(3));
        assertTrue(library.findCopy("C-001").isAvailable());
        assertFalse(loan.isOpen());
        assertEquals(DAY.plusDays(3), loan.getReturnDate());
        assertEquals(0, library.countOpenLoans("M-01"));
    }

    @Test
    void returningAnUnknownCopyIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> library.returnCopy("C-999", DAY));
    }

    @Test
    void returningACopyThatIsNotOnLoanIsRejected() {
        assertThrows(IllegalStateException.class, () -> library.returnCopy("C-001", DAY));
    }

    @Test
    void aReturnedCopyCanBeLentAgain() {
        library.lend("M-01", "C-001", DAY);
        library.returnCopy("C-001", DAY.plusDays(1));
        Loan loan = library.lend("M-01", "C-001", DAY.plusDays(2));
        assertTrue(loan.isOpen());
        assertNull(loan.getReturnDate());
    }

    @Test
    void searchIgnoresCase() {
        library.addBook(new Book("978-0-00-000002-8", "Clean Code", 2008));
        assertEquals(1, library.searchByTitle("SOFTWARE").size());
        assertEquals(1, library.searchByTitle("clean").size());
    }

    @Test
    void searchWithoutMatchReturnsAnEmptyList() {
        assertTrue(library.searchByTitle("zzz").isEmpty());
    }
}
