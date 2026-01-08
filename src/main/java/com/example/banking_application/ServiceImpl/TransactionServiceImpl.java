package com.example.banking_application.ServiceImpl;
import com.example.banking_application.Entity.Account;
import com.example.banking_application.Entity.Transaction;
import com.example.banking_application.Repository.AccountRepository;
import com.example.banking_application.Repository.TransactionRepository;
import com.example.banking_application.Service.EmailService;
import com.example.banking_application.Service.TransactionService;
import com.itextpdf.text.log.Logger;
import com.itextpdf.text.log.LoggerFactory;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransactionServiceImpl implements TransactionService {

    private static final BigDecimal DAILY_LIMIT = new BigDecimal("50000");
    private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("5000");
    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private EmailService emailService;

    public String generateAndSendOtp(String accountNo) {
        Account account = accountRepository.findByAccountNumber(accountNo)
                .orElseThrow(() -> new RuntimeException("Account not found!"));
        return emailService.sendOtp(account.getCustomer().getEmail());
    }

    private void checkDailyLimit(String accountNo, BigDecimal amount) {
        BigDecimal dailyTotal = transactionRepository.calculateDailyTransactionAmount(accountNo, LocalDateTime.now().toLocalDate());
        if (dailyTotal.add(amount).compareTo(DAILY_LIMIT) > 0) {
            emailService.sendTransactionAlert(
                    accountRepository.findByAccountNumber(accountNo)
                            .orElseThrow(() -> new RuntimeException("Account not found!"))
                            .getCustomer()
                            .getEmail(),
                    "Daily transaction limit exceeded"
            );
            throw new RuntimeException("Daily transaction limit exceeded");
        }
    }

    @Transactional
    public Transaction deposit(String accountNo, BigDecimal amount, String transactionMode, String otp) {
        Account account = accountRepository.findByAccountNumber(accountNo)
                .orElseThrow(() -> new RuntimeException("Account not found!"));
        if (!emailService.verifyOtp(account.getCustomer().getEmail(), otp)) {
            throw new RuntimeException("Invalid OTP");
        }
        checkDailyLimit(accountNo, amount);
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        Transaction transaction = createTransaction(null, account, amount, "DEPOSIT", transactionMode);
        emailService.sendTransactionEmail
                (account.getCustomer().getEmail(),
                        transaction.getTransactionId(),
                        transaction.getTransactionDate(),
                        "Deposit",
                        amount, account.getBalance(),
                        transactionMode);
        return transaction;
    }

    @Transactional
    public Transaction withdraw(String accountNo, BigDecimal amount, String transactionMode, String otp) {
        Account account = accountRepository.findByAccountNumber(accountNo)
                .orElseThrow(() -> new RuntimeException("Account not found!"));
        if (!emailService.verifyOtp(account.getCustomer().getEmail(), otp)) {
            throw new RuntimeException("Invalid OTP");
        }
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }
        if (account.getBalance().subtract(amount).compareTo(MINIMUM_BALANCE) < 0) {
            emailService.sendLowBalanceAlert(account.getCustomer().getEmail(), account.getBalance());
            throw new RuntimeException("Cannot withdraw: Balance would fall below minimum balance.");
        }
        checkDailyLimit(accountNo, amount);
        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);
        Transaction transaction = createTransaction(account, null, amount, "WITHDRAWAL", transactionMode);
        emailService.sendTransactionEmail(account.getCustomer().getEmail(), transaction.getTransactionId(), transaction.getTransactionDate(), "Withdrawal", amount, account.getBalance(), transactionMode);
        return transaction;
    }

    @Transactional
    public Transaction transfer(String fromAccountNo, String toAccountNo, BigDecimal amount, String transactionMode, String otp) {
        Account fromAccount = accountRepository.findByAccountNumber(fromAccountNo)
                .orElseThrow(() -> new RuntimeException("Sender account not found!"));
        if (!emailService.verifyOtp(fromAccount.getCustomer().getEmail(), otp)) {
            throw new RuntimeException("Invalid OTP");
        }
        Account toAccount = accountRepository.findByAccountNumber(toAccountNo)
                .orElseThrow(() -> new RuntimeException("Receiver account not found!"));
        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }
        if (fromAccount.getBalance().subtract(amount).compareTo(MINIMUM_BALANCE) < 0) {
            emailService.sendLowBalanceAlert(fromAccount.getCustomer().getEmail(), fromAccount.getBalance());
            throw new RuntimeException("Cannot transfer: Sender balance would fall below minimum balance.");
        }
        checkDailyLimit(fromAccountNo, amount);
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        Transaction transaction = createTransaction(fromAccount, toAccount, amount, "TRANSFER", transactionMode);
        emailService.sendTransactionEmail(fromAccount.getCustomer().getEmail(), transaction.getTransactionId(), transaction.getTransactionDate(), "Transfer Sent", amount, fromAccount.getBalance(), transactionMode);
        emailService.sendTransactionEmail(toAccount.getCustomer().getEmail(), transaction.getTransactionId(), transaction.getTransactionDate(), "Transfer Received", amount, toAccount.getBalance(), transactionMode);
        return transaction;
    }

    public Transaction createTransaction(Account fromAccount, Account toAccount, BigDecimal amount, String type, String mode) {
        Transaction transaction = new Transaction();
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(amount);
        transaction.setTransactionType(Transaction.TransactionType.valueOf(type));
        transaction.setTransactionMode(Transaction.TransactionMode.valueOf(mode));
        transaction.setTransactionDate(LocalDateTime.now());
        return transactionRepository.save(transaction);
    }
}
