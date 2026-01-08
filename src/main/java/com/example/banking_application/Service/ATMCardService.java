package com.example.banking_application.Service;
import com.example.banking_application.Entity.ATMCard;
import com.example.banking_application.Repository.ATMCardRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ATMCardService {
    @Autowired
    private ATMCardRepository atmCardRepository;

    @Transactional
    public String changePin(String cardNumber, Integer oldPin, Integer newPin) {
        ATMCard atmCard = atmCardRepository.findById(cardNumber)
                .orElseThrow(() -> new IllegalArgumentException("ATM Card not found"));
        if (!atmCard.getPin().equals(oldPin)) {
            throw new IllegalArgumentException("Incorrect old PIN");
        }
        atmCard.setPin(newPin);
        atmCardRepository.save(atmCard);
        return "PIN changed successfully";
    }
}

