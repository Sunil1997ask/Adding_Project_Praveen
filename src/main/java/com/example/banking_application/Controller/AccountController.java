package com.example.banking_application.Controller;
import com.example.banking_application.DTO.AccountDTO;
import com.example.banking_application.Entity.Account;
import com.example.banking_application.Service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;
    @PreAuthorize("hasAnyAuthority('ROLE_STAFF','ROLE_MANAGER')")
    @PostMapping("/create")
    public Account createAccount(@RequestBody AccountDTO accountDTO) {
        return accountService.createAccount(accountDTO);
    }
    @PreAuthorize("hasAnyAuthority('ROLE_STAFF','ROLE_MANAGER')")
    @GetMapping("/customer/{customerId}")
    public Account getAccountByCustomerId(@PathVariable String customerId) {
        return accountService.getAccountByCustomerId(customerId);
    }
    @PreAuthorize("hasAnyAuthority('ROLE_STAFF','ROLE_MANAGER')")
    @PutMapping("/update")
    public Account updateAccount(@RequestParam String accountNumber,
                                 @RequestParam Boolean isActive) {
        return accountService.updateAccount(accountNumber, isActive);
    }
    @PreAuthorize("hasAnyAuthority('ROLE_STAFF','ROLE_MANAGER')")
    @DeleteMapping("/delete/{accountNumber}")
    public String deleteAccount(@PathVariable String accountNumber) {
        accountService.deleteAccount(accountNumber);
        return "Account " + accountNumber + " deactivated successfully";
    }
}
