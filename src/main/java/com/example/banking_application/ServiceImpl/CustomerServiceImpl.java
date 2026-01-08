package com.example.banking_application.ServiceImpl;
import com.example.banking_application.Entity.Customer;
import com.example.banking_application.Repository.CustomerRepository;
import com.example.banking_application.Service.CustomerService;
import com.example.banking_application.Service.EmailService;
import com.example.banking_application.Service.OtpDetails;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EmailService emailService;
    private final Map<String, OtpDetails> otpStore = new HashMap<>();
    private static final long OTP_EXPIRY_TIME = 5 * 60 * 1000; // 5 minutes
    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z]{2,6}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX, Pattern.CASE_INSENSITIVE);
    public void CustomerService(CustomerRepository customerRepository, EmailService emailService) {
        this.customerRepository = customerRepository;
        this.emailService = emailService;
    }

    private String generateCustomerId() {
        Random random = new Random();
        int randomDigits = 10000 + random.nextInt(90000); // Generates a 5-digit number
        return "ICICI" + randomDigits;
    }

    @Transactional
    public Customer registerCustomer(final Customer customer) {
        String generatedCustomerId = generateCustomerId();
        customer.setCustomerId(generatedCustomerId);
        if (!EMAIL_PATTERN.matcher(customer.getEmail()).matches()) {
            throw new IllegalArgumentException("Error: Invalid email format. Please enter a valid email.");
        }
        if (customerRepository.findByEmail(customer.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Error: The email '" + customer.getEmail() + "' is already in use.");
        }
        if (customerRepository.findByUserName(customer.getUserName()).isPresent()) {
            throw new IllegalArgumentException("Error: The username '" + customer.getUserName() + "' is already taken.");
        }
        Customer savedCustomer = customerRepository.save(customer);
        emailService.sendCustomerRegistrationEmail(savedCustomer);
        return savedCustomer;
    }

    @Transactional
    public Customer updateCustomer(final String customerId, final Customer customerDetails) {
        Customer oldCustomer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Error: Customer with ID '" + customerId + "' not found"));

        if (!EMAIL_PATTERN.matcher(customerDetails.getEmail()).matches()) {
            throw new IllegalArgumentException("Error: Invalid email format. Please enter a valid email.");
        }
        if (!oldCustomer.getEmail().equals(customerDetails.getEmail()) &&
                customerRepository.findByEmail(customerDetails.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Error: The email '" + customerDetails.getEmail() + "' is already in use.");
        }
        if (!oldCustomer.getUserName().equals(customerDetails.getUserName()) &&
                customerRepository.findByUserName(customerDetails.getUserName()).isPresent()) {
            throw new IllegalArgumentException("Error: The username '" + customerDetails.getUserName() + "' is already taken.");
        }
        oldCustomer.setFullName(customerDetails.getFullName());
        oldCustomer.setMobileNo(customerDetails.getMobileNo());
        oldCustomer.setEmail(customerDetails.getEmail());
        oldCustomer.setPanNo(customerDetails.getPanNo());
        oldCustomer.setDob(customerDetails.getDob());
        oldCustomer.setGender(customerDetails.getGender());
        oldCustomer.setAddress(customerDetails.getAddress());
        oldCustomer.setUserName(customerDetails.getUserName());
        oldCustomer.setPassword(customerDetails.getPassword());
        Customer updatedCustomer = customerRepository.save(oldCustomer);
        emailService.sendCustomerUpdateEmail(oldCustomer, updatedCustomer);
        return updatedCustomer;
    }

    public String sendOtp(final String email) {
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Error: Invalid email format. Please enter a valid email.");
        }
        String otp = emailService.sendOtp(email);
        otpStore.put(email, new OtpDetails(otp, System.currentTimeMillis()));
        return otp;
    }

    public boolean verifyOtp(final String email, final String otp) {
        OtpDetails otpDetails = otpStore.get(email);
        if (otpDetails == null) {
            return false;
        }
        long currentTime = System.currentTimeMillis();
        if (currentTime - otpDetails.getTimestamp() > OTP_EXPIRY_TIME) {
            otpStore.remove(email);
            return false;
        }
        if (otpDetails.getOtp().equals(otp)) {
            otpStore.remove(email);
            return true;
        }
        return false;
    }

    @Transactional
    public void deleteCustomer(final String customerId) {
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            throw new RuntimeException("Error: Customer with ID '" + customerId + "' not found");
        }
        customerRepository.deleteById(customerId);
        emailService.sendEmail(
                customerOpt.get().getEmail(),
                "Account Deletion Confirmation",
                "Dear " + customerOpt.get().getFullName() + ",\n\n"
                        + "Your account has been successfully deleted from ICICI Bank. If this was not requested by you, please contact support immediately.\n\n"
                        + "Thank you for banking with us.\nICICI Bank"
        );
    }

    public Optional<Customer> getCustomerById(final String customerId) {
        return customerRepository.findById(customerId);
    }
}

































//    @Transactional
//    public Customer updateCustomer(final String customerId, final Customer customerDetails) {
//        Customer customer = customerRepository.findById(customerId)
//                .orElseThrow(() -> new RuntimeException("Error: Customer with ID '" + customerId + "' not found"));
//        if (!EMAIL_PATTERN.matcher(customerDetails.getEmail()).matches()) {
//            throw new IllegalArgumentException("Error: Invalid email format. Please enter a valid email.");
//        }
//        if (!customer.getEmail().equals(customerDetails.getEmail()) &&
//                customerRepository.findByEmail(customerDetails.getEmail()).isPresent()) {
//            throw new IllegalArgumentException("Error: The email '" + customerDetails.getEmail() + "' is already in use.");
//        }
//        if (!customer.getUserName().equals(customerDetails.getUserName()) &&
//                customerRepository.findByUserName(customerDetails.getUserName()).isPresent()) {
//            throw new IllegalArgumentException("Error: The username '" + customerDetails.getUserName() + "' is already taken.");
//        }
//        customer.setFullName(customerDetails.getFullName());
//        customer.setMobileNo(customerDetails.getMobileNo());
//        customer.setEmail(customerDetails.getEmail());
//        customer.setPanNo(customerDetails.getPanNo());
//        customer.setDob(customerDetails.getDob());
//        customer.setGender(customerDetails.getGender());
//        customer.setAddress(customerDetails.getAddress());
//        customer.setUserName(customerDetails.getUserName());
//        customer.setPassword(customerDetails.getPassword());
//        Customer updatedCustomer = customerRepository.save(customer);
//        emailService.sendCustomerUpdateEmail(updatedCustomer);
//        return updatedCustomer;
//    }


