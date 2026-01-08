package com.example.banking_application.ServiceImpl;
import com.example.banking_application.Service.MiniStatementService;
import com.example.banking_application.Service.PdfService;
import org.springframework.stereotype.Service;
import com.example.banking_application.Entity.Account;
import com.example.banking_application.Entity.Transaction;
import com.example.banking_application.Repository.AccountRepository;
import com.example.banking_application.Repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@Service
public class MiniStatementServiceImpl implements MiniStatementService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PdfService pdfService;

    public byte[] generateMiniStatementPdf(String accountNo) {
        Account account = accountRepository.findByAccountNumber(accountNo)
                .orElseThrow(() -> new RuntimeException(" Account not found for account number: " + accountNo));
        if (account.getCustomer() == null) {
            throw new RuntimeException(" Customer details not found for account number: " + accountNo);
        }
        String customerName = account.getCustomer().getFullName();
        System.out.println(" Generating Mini Statement for: " + customerName);
        List<Transaction> transactions = transactionRepository.findRecentTransactions(accountNo);
        if (transactions.isEmpty()) {
            System.out.println("No transactions found for account number: " + accountNo);
         return new byte[0];
        }
        return pdfService.generateMiniStatement(transactions, customerName);
    }
}






















// 🔹 Fetch Last 5 Transactions
//        List<Transaction> transactions = transactionRepository
//                .findTop5ByFromAccount_AccountNumberOrToAccount_AccountNumberOrderByTransactionDateDesc(accountNo, accountNo);
