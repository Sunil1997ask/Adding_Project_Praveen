package com.example.banking_application.Controller;
import com.example.banking_application.Entity.Customer;
import com.example.banking_application.Service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;
@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/sendOtp")
    public ResponseEntity<String> sendOtp(@RequestParam String email) {
        try {
            String otp = customerService.sendOtp(email);
            return ResponseEntity.ok("OTP sent successfully: " + otp);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send OTP: " + e.getMessage());
        }
    }

    @PostMapping("/verifyOtp")
    public ResponseEntity<String> verifyOtp(@RequestParam String email, @RequestParam String otp) {
        boolean isVerified = customerService.verifyOtp(email, otp);
        return isVerified ? ResponseEntity.ok("OTP verified successfully") : ResponseEntity.badRequest().body("Invalid or expired OTP");
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(@RequestBody Customer customer) {
        try {
            Customer savedCustomer = customerService.registerCustomer(customer);
            return new ResponseEntity<>(savedCustomer, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error registering customer: " + e.getMessage());
        }
    }

    @PreAuthorize("hasAnyAuthority('ROLE_STAFF','ROLE_MANAGER','ROLE_CUSTOMER')")
    @PutMapping("/update/{customerId}")
    public ResponseEntity<?> updateCustomer(@PathVariable String customerId, @RequestBody Customer customerDetails) {
        try {
            Optional<Customer> existingCustomer = customerService.getCustomerById(customerId);
            if (existingCustomer.isPresent()) {
                Customer updatedCustomer = customerService.updateCustomer(customerId, customerDetails);
                return new ResponseEntity<>(updatedCustomer, HttpStatus.OK);
            }
            return new ResponseEntity<>("Customer not found", HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating customer: " + e.getMessage());
        }
    }

    @PreAuthorize("hasAnyAuthority('ROLE_STAFF','ROLE_MANAGER','ROLE_CUSTOMER')")
    @GetMapping("/get/{customerId}")
    public ResponseEntity<Object> getCustomerById(@PathVariable String customerId) {
        try {
            Optional<Customer> customer = customerService.getCustomerById(customerId);
            return customer.isPresent()
                    ? ResponseEntity.ok(customer.get())  //  OK response with Customer
                    : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found"); //  NOT_FOUND with String
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching customer: " + e.getMessage());
        }
    }

    @PreAuthorize("hasAnyAuthority('ROLE_STAFF','ROLE_MANAGER')")
    @DeleteMapping("/delete/{customerId}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String customerId) {
        try {
            customerService.deleteCustomer(customerId);
            return ResponseEntity.ok("Customer deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting customer: " + e.getMessage());
        }
    }
}

















//
//    // ✅ 5. Assign Role to Customer
//    @PostMapping("/assignRole/{customerId}")
//    public ResponseEntity<?> assignRoleToCustomer(@PathVariable String customerId, @RequestParam String roleName) {
//        try {
//            Customer updatedCustomer = customerService.assignRoleToCustomer(customerId, roleName);
//            return new ResponseEntity<>(updatedCustomer, HttpStatus.OK);
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error assigning role: " + e.getMessage());
//        }
//    }