package com.example.banking_application.Repository;
import com.example.banking_application.Entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {
    Optional<Account> findFirstByCustomer_CustomerId(String customerId);
    long countByBranchName(String branchName);
    Optional<Account> findByAccountNumber(String accountNumber);

}
