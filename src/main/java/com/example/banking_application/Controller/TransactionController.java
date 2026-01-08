package com.example.banking_application.Controller;
import com.example.banking_application.Entity.Transaction;
import com.example.banking_application.Service.EmailService;
import com.example.banking_application.Service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;
    @Autowired
    private EmailService emailService;

    @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER','ROLE_STAFF')")
    @PostMapping("/generate-otp")
    public ResponseEntity<String> generateOtp(@RequestParam String accountNo) {
        String otp = transactionService.generateAndSendOtp(accountNo);
        return ResponseEntity.ok("OTP sent successfully to registered email.");
    }

    @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER','ROLE_STAFF')")
    @PostMapping("/deposit")
    public ResponseEntity<Transaction> deposit(
            @RequestParam String accountNo,
            @RequestParam BigDecimal amount,
            @RequestParam String transactionMode,
            @RequestParam String otp) {

        Transaction transaction = transactionService.deposit(accountNo, amount, transactionMode, otp);
        return ResponseEntity.ok(transaction);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER','ROLE_STAFF')")
    @PostMapping("/withdraw")
    public ResponseEntity<Transaction> withdraw(
            @RequestParam String accountNo,
            @RequestParam BigDecimal amount,
            @RequestParam String transactionMode,
            @RequestParam String otp) {

        Transaction transaction = transactionService.withdraw(accountNo, amount, transactionMode, otp);
        return ResponseEntity.ok(transaction);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER','ROLE_STAFF')")
    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(
            @Valid @RequestParam String fromAccountNo,
            @Valid @RequestParam String toAccountNo,
            @RequestParam BigDecimal amount,
            @RequestParam String transactionMode,
            @RequestParam String otp) {

        Transaction transaction = transactionService.transfer(fromAccountNo, toAccountNo, amount, transactionMode, otp);
        return ResponseEntity.ok(transaction);
    }
}
