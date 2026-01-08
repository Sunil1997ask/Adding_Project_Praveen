package com.example.banking_application.Service;
import com.example.banking_application.Entity.Account;
import com.example.banking_application.Entity.Transaction;
import com.example.banking_application.Repository.AccountRepository;
import com.example.banking_application.Repository.TransactionRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface TransactionService {

    String generateAndSendOtp(String accountNo);
    Transaction deposit(String accountNo, BigDecimal amount, String transactionMode, String otp);
    Transaction withdraw(String accountNo, BigDecimal amount, String transactionMode, String otp) ;
    Transaction transfer(String fromAccountNo, String toAccountNo, BigDecimal amount, String transactionMode, String otp);
    Transaction createTransaction(Account fromAccount, Account toAccount, BigDecimal amount, String type, String mode);
}