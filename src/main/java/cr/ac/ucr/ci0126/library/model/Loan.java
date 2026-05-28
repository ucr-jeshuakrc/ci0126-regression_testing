package cr.ac.ucr.ci0126.library.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    private String borrowerName;

    @Column(nullable = false)
    private LocalDate borrowedAt;

    @Column(nullable = false)
    private LocalDate dueAt;

    private LocalDate returnedAt;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal lateFee = BigDecimal.ZERO;

    protected Loan() {
    }

    public Loan(Book book, String borrowerName, LocalDate borrowedAt, LocalDate dueAt) {
        this.book = book;
        this.borrowerName = borrowerName;
        this.borrowedAt = borrowedAt;
        this.dueAt = dueAt;
        this.lateFee = BigDecimal.ZERO;
    }

    public Long getId() {
        return id;
    }

    public Book getBook() {
        return book;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public LocalDate getBorrowedAt() {
        return borrowedAt;
    }

    public LocalDate getDueAt() {
        return dueAt;
    }

    public LocalDate getReturnedAt() {
        return returnedAt;
    }

    public BigDecimal getLateFee() {
        return lateFee;
    }

    public boolean isActive() {
        return returnedAt == null;
    }

    public void markReturned(LocalDate returnedAt, BigDecimal lateFee) {
        this.returnedAt = returnedAt;
        this.lateFee = lateFee;
    }
}
