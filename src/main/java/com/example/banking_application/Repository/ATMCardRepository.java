package com.example.banking_application.Repository;
import com.example.banking_application.Entity.ATMCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ATMCardRepository extends JpaRepository<ATMCard, String> {
    Optional<ATMCard> findByCardNumber(String cardNumber);
    Optional<ATMCard> findByAccount_AccountNumber(String accountNumber);
    boolean existsByCardNumber(String cardNumber);
}
