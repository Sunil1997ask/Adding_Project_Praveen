package com.example.banking_application.Entity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "atm_cards")
public class ATMCard {

    @Id
    @Column(unique = true, nullable = false)
    private String cardNumber;

    @ManyToOne
    @JoinColumn(name = "account_number", referencedColumnName = "accountNumber", nullable = false)
    private Account account;

    @Transient
    private String cardHolderName;

    @Column(nullable = false)
    private String cardType;

    @Column(nullable = false)
    private Boolean isActive;

    @Column(nullable = false)
    private LocalDateTime expiryDate;

    @Column(nullable = false)
    private Integer pin;

    @CreationTimestamp
    private LocalDateTime issuedAt;

    public String getCardHolderName() {
        return account.getCustomer().getFullName();
    }
}
