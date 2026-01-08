package com.example.banking_application.DTO;
import java.math.BigDecimal;
import java.util.UUID;

public class AccountDTO {
    private String customerId;
    private String accountType;
    private String branchName;
    private String ifscCode;
    private BigDecimal balance;

    public AccountDTO() {}
    public AccountDTO(String customerId, String accountType, String branchName, String ifscCode, BigDecimal balance) {
        this.customerId = customerId;
        this.accountType = accountType;
        this.branchName = branchName;
        this.ifscCode = ifscCode;
        this.balance = balance;
    }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }
    public String getIfscCode() { return ifscCode; }
    public void setIfscCode(String ifscCode) { this.ifscCode = ifscCode; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

}
