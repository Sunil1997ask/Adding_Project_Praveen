package com.example.banking_application.Service;
import com.example.banking_application.Entity.Customer;
import com.example.banking_application.Repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Pattern;

public interface CustomerService {

     Customer registerCustomer(final Customer customer);
     Customer updateCustomer(final String customerId, final Customer customerDetails);
     String sendOtp(final String email);
     boolean verifyOtp(final String email, final String otp);
     void deleteCustomer(final String customerId);
     Optional<Customer> getCustomerById(final String customerId);


}