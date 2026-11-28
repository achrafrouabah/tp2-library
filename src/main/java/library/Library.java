package library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Registers books, copies and members, and manages the loans. */
public class Library {
    /** Maximum number of loans in progress for one member. */
    public static final int MAX_LOANS = 5;

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<String, Copy> copies = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book is required");
        }
        if (books.containsKey(book.getIsbn())) {
            throw new IllegalStateException("Book already registered: " + book.getIsbn());
        }
        books.put(book.getIsbn(), book);
    }

    public Copy addCopy(String isbn, String inventoryNumber) {
        Book book = books.get(isbn);
        if (book == null) {
            throw new IllegalArgumentException("Unknown ISBN: " + isbn);
        }
        if (copies.containsKey(inventoryNumber)) {
            throw new IllegalStateException("Copy already registered: " + inventoryNumber);
        }
        Copy copy = new Copy(inventoryNumber, book);
        copies.put(inventoryNumber, copy);
        return copy;
    }

    public void registerMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member is required");
        }
        if (members.containsKey(member.getNumber())) {
            throw new IllegalStateException("Member already registered: " + member.getNumber());
        }
        members.put(member.getNumber(), member);
    }

    public Book findBook(String isbn) { return books.get(isbn); }
    public Copy findCopy(String inventoryNumber) { return copies.get(inventoryNumber); }
    public Member findMember(String number) { return members.get(number); }

    /** Number of loans in progress for a member. */
    public int countOpenLoans(String memberNumber) {
        int count = 0;
        for (Loan loan : loans) {
            if (loan.isOpen() && loan.getMember().getNumber().equals(memberNumber)) {
                count++;
            }
        }
        return count;
    }

    public Loan lend(String memberNumber, String inventoryNumber, LocalDate today) {
        Member member = members.get(memberNumber);
        if (member == null) {
            throw new IllegalArgumentException("Unknown member: " + memberNumber);
        }
        Copy copy = copies.get(inventoryNumber);
        if (copy == null) {
            throw new IllegalArgumentException("Unknown copy: " + inventoryNumber);
        }
        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy not available: " + inventoryNumber);
        }
        if (countOpenLoans(memberNumber) >= MAX_LOANS) {
            throw new IllegalStateException("Too many loans for member " + memberNumber);
        }
        Loan loan = new Loan(member, copy, today);
        copy.setAvailable(false);
        loans.add(loan);
        return loan;
    }

    public Loan returnCopy(String inventoryNumber, LocalDate today) {
        Copy copy = copies.get(inventoryNumber);
        if (copy == null) {
            throw new IllegalArgumentException("Unknown copy: " + inventoryNumber);
        }
        for (Loan loan : loans) {
            if (loan.isOpen() && loan.getCopy().equals(copy)) {
                loan.close(today);
                copy.setAvailable(true);
                return loan;
            }
        }
        throw new IllegalStateException("Copy is not on loan: " + inventoryNumber);
    }

    /** Books whose title contains the keyword, ignoring case. */
    public List<Book> searchByTitle(String keyword) {
        if (keyword == null) {
            throw new IllegalArgumentException("Keyword is required");
        }
        String k = keyword.toLowerCase();
        List<Book> result = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getTitle().toLowerCase().contains(k)) {
                result.add(book);
            }
        }
        return result;
    }
}
