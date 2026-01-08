package com.example.banking_application.Controller;
import com.example.banking_application.Service.ATMCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/atm")
public class ATMCardController {

    @Autowired
    private ATMCardService atmCardService;

    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    @PutMapping("/change-pin")
    public String changePin(@RequestParam String cardNumber, @RequestParam Integer oldPin, @RequestParam Integer newPin) {
        return atmCardService.changePin(cardNumber, oldPin, newPin);
    }
}
