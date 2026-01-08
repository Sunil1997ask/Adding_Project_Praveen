package com.example.banking_application.ServiceImpl;
import com.example.banking_application.DTO.AccountDTO;
import com.example.banking_application.Entity.ATMCard;
import com.example.banking_application.Entity.Account;
import com.example.banking_application.Entity.Customer;
import com.example.banking_application.Repository.ATMCardRepository;
import com.example.banking_application.Repository.AccountRepository;
import com.example.banking_application.Repository.CustomerRepository;
import com.example.banking_application.Service.AccountService;
import com.example.banking_application.Service.EmailService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AccountServiceImpl implements AccountService {
    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ATMCardRepository atmCardRepository;

    @Autowired
    private EmailService emailService;

    private static final Map<String, String> branchCodes = Map.of(
            "Ramanathapuram", "641045",
            "Rspuram", "641002",
            "Saravanampatti", "641035",
            "Gandhipuram", "641012",
            "Ukkadam", "641001",
            "Singanallur", "641005"
    );
    private static final Map<String, String> ifscCodes = Map.of(
            "Ramanathapuram", "ICIC0001549",
            "Rspuram", "ICIC0000342",
            "Saravanampatti", "ICIC0002189",
            "Gandhipuram", "ICIC0007307",
            "Ukkadam", "ICIC0000016",
            "Singanallur", "ICIC0007737"
    );

    @Transactional
    public Account createAccount(AccountDTO accountDTO) {
        String customerId = accountDTO.getCustomerId();
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        String accountNumber = generateAccountNumber(accountDTO.getBranchName());
        if (accountNumber == null || accountNumber.isEmpty()) {
            throw new IllegalArgumentException("Account number generation failed");
        }
        Account account = new Account(
                accountNumber,
                customer,
                accountDTO.getAccountType(),
                accountDTO.getBranchName(),
                getIfscCodeForBranch(accountDTO.getBranchName()),
                true,
                accountDTO.getBalance(),
                LocalDateTime.now()
        );

        Account savedAccount = accountRepository.save(account);
        createATMCardForAccount(savedAccount);
        emailService.sendAccountCreationEmail(customer, savedAccount);
        return savedAccount;
    }

    private void createATMCardForAccount(Account account) {
        String cardNumber = generateATMCardNumber();
        String maskedCardNumber = cardNumber.replaceAll("(\\d{4})(\\d{12})", "$1************");
        ATMCard atmCard = ATMCard.builder()
                .cardNumber(cardNumber)
                .account(account)
                .cardType("Debit")
                .isActive(true)
                .expiryDate(LocalDateTime.now().plusYears(5))
                .pin(generatePin())
                .build();
        atmCardRepository.save(atmCard);
        emailService.sendATMCardIssuedEmail(account, maskedCardNumber, atmCard.getExpiryDate());
    }

    private String generateATMCardNumber() {
        return "4021" + String.format("%012d", atmCardRepository.count() + 1);
    }

    private int generatePin() {
        return (int) (Math.random() * 9000) + 1000;
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Account getAccountByCustomerId(String customerId) {
        Long customerIdLong = Long.parseLong(customerId);
        return accountRepository.findFirstByCustomer_CustomerId(String.valueOf(customerIdLong))
                .orElseThrow(() -> new RuntimeException("No account found for customer ID: " + customerId));
    }

    @Transactional
    public Account updateAccount(String accountNumber, Boolean isActive) {
        Account account = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account.setIsActive(isActive);
        Account updatedAccount = accountRepository.save(account);
        emailService.sendAccountStatusUpdateEmail(updatedAccount);
        return updatedAccount;
    }

    @Transactional
    public void deleteAccount(String accountNumber) {
        Account account = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account.setIsActive(false);
        accountRepository.save(account);
        emailService.sendAccountClosureEmail(account);
    }

    public String generateAccountNumber(String branchName) {
        String branchCode = branchCodes.get(branchName);
        long nextNumber = accountRepository.countByBranchName(branchName) + 1;
        if (branchCode == null) {
            throw new IllegalArgumentException("Invalid branch name: " + branchName);
        }
        return branchCode + String.format("%06d", nextNumber);
    }

    public String getIfscCodeForBranch(String branchName) {
        String ifscCode = ifscCodes.get(branchName);
        if (ifscCode == null) {
            throw new IllegalArgumentException("Invalid branch name: " + branchName);
        }
        return ifscCode;
    }
}




























//        emailService.sendEmail(
//                account.getCustomer().getEmail(),
//                "ICICI Bank - ATM Card Issued",
//                "Dear " + account.getCustomer().getFullName() + ",\n\n"
//                        + "Your new ATM card has been successfully issued.\n"
//                        + "Card Number: " + maskedCardNumber + "\n"
//                        + "Expiry Date: " + atmCard.getExpiryDate() + "\n\n"
//                        + "Thank you for banking with us.\nICICI Bank"
//        );








//        emailService.sendEmail(
//                updatedAccount.getCustomer().getEmail(),
//                "ICICI Bank - Account Status Updated",
//                "Dear " + updatedAccount.getCustomer().getFullName() + ",\n\n"
//                        + "Your account status has been updated.\n"
//                        + "Account Number: " + updatedAccount.getAccountNumber() + "\n"
//                        + "Status: " + (updatedAccount.getIsActive() ? "Active" : "Inactive") + "\n\n"
//                        + "If you have any concerns, please contact our support team.\n"
//                        + "Thank you for banking with us.\nICICI Bank"
//        );













//        emailService.sendEmail(
//                account.getCustomer().getEmail(),
//                "ICICI Bank - Account Closure Confirmation",
//                "Dear " + account.getCustomer().getFullName() + ",\n\n"
//                        + "Your account has been successfully closed.\n"
//                        + "Account Number: " + account.getAccountNumber() + "\n\n"
//                        + "If this was not requested by you, please contact customer support immediately.\n"
//                        + "Thank you for banking with us.\nICICI Bank"
//        );















