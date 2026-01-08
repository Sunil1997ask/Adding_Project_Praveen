package com.example.banking_application.Entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@Entity
@Table(name = "transactions")
@SequenceGenerator(name = "transaction_seq", sequenceName = "transaction_seq", allocationSize = 1)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "transaction_seq")
    @Column(name = "transaction_id")
    private Long transactionId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_account_id", nullable = true)
    private Account fromAccount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_account_id", nullable = true)
    private Account toAccount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;
    public enum TransactionType {
        DEPOSIT,
        WITHDRAWAL,
        TRANSFER;
    }
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionMode transactionMode; // Enum for better validation

    public enum TransactionMode {
        ONLINE,
        NEFT,
        RTGS,
        IMPS,
        UPI,
        ATM;
    }

    @Column(nullable = false)
    private LocalDateTime transactionDate;

    public BigDecimal getBalanceAfterTransaction() {
        if (toAccount != null) {
            return toAccount.getBalance();
        } else if (fromAccount != null) {
            return fromAccount.getBalance();
        }
        return BigDecimal.ZERO;
    }
    public Transaction() {
    }
}
