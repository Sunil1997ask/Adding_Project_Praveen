package com.example.banking_application.Service;
import com.example.banking_application.Entity.Account;
import com.example.banking_application.Entity.Transaction;
import com.example.banking_application.Repository.AccountRepository;
import com.example.banking_application.Repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

public interface MiniStatementService {

    public byte[] generateMiniStatementPdf(String accountNo);

}