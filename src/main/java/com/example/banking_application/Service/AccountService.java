package com.example.banking_application.Service;
import com.example.banking_application.DTO.AccountDTO;
import com.example.banking_application.Entity.Account;
import java.util.List;

public interface AccountService {

    Account createAccount(AccountDTO accountDTO);
    List<Account> getAllAccounts();
    Account getAccountByCustomerId(String customerId);
    Account updateAccount(String accountNumber, Boolean isActive);
    void deleteAccount(String accountNumber);
    String generateAccountNumber(String branchName);
    String getIfscCodeForBranch(String branchName);
}
































//    static final Map<String, String> branchCodes = Map.of(
//            "Ramanathapuram", "641045",
//            "Rspuram", "641002",
//            "Saravanampatti", "641035",
//            "Gandhipuram", "641012",
//            "Ukkadam", "641001",
//            "Singanallur", "641005"
//    );
//    static final Map<String, String> ifscCodes = Map.of(
//            "Ramanathapuram", "ICIC0001549",
//            "Rspuram", "ICIC0000342",
//            "Saravanampatti", "ICIC0002189",
//            "Gandhipuram", "ICIC0007307",
//            "Ukkadam", "ICIC0000016",
//            "Singanallur", "ICIC0007737"
//    );