package com.example.banking_application.Repository;
import com.example.banking_application.Entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t WHERE t.fromAccount.accountNumber = :accountNo OR t.toAccount.accountNumber = :accountNo ORDER BY t.transactionDate DESC")
    List<Transaction> findRecentTransactions(@Param("accountNo") String accountNo);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.fromAccount.accountNumber = :accountNo AND DATE(t.transactionDate) = :today")
    BigDecimal calculateDailyTransactionAmount(@Param("accountNo") String accountNo, @Param("today") LocalDate today);























//    List<Transaction> findByFromAccountAndTransactionDateBetweenOrderByTransactionDateDesc(
//            Account account, LocalDateTime startOfDay, LocalDateTime endOfDay
//    );
//
//    List<Transaction> findByFromAccountOrToAccountOrderByTransactionDateDesc(
//            Account fromAccount, Account toAccount
//    );
//
//
//    List<Transaction> findTop5ByFromAccount_AccountNumberOrToAccount_AccountNumberOrderByTransactionDateDesc(String fromAccount, String toAccount);
}




//    List<Transaction> findTop5ByFromAccountOrToAccountOrderByTransactionDateDesc(Account account, Account account1);
//}
