package com.example.banking_application.Repository;
import com.example.banking_application.Entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {
    Optional<Customer> findByUserName(String userName);
    Optional<Customer> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByUserName(String userName);
}
