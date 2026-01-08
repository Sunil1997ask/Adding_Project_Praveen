package com.example.banking_application.Service;
import com.example.banking_application.Entity.Account;
import com.example.banking_application.Entity.Customer;
import com.example.banking_application.Repository.TransactionRepository;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamSource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private TransactionRepository transactionRepository;

    private final Map<String, OtpDetails> otpStore = new ConcurrentHashMap<>();

    public void sendMiniStatementEmail(String email, byte[] pdfData) {
        if (email == null || email.isEmpty() || pdfData == null) {
            System.out.println(" Mini Statement email failed: Missing data.");
            return;
        }
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(email);
            helper.setSubject("Your Mini Statement");
            helper.setText("Dear Customer,\n\nPlease find attached your latest mini statement.\n\nThank you for banking with us.\nICICI Bank");
            InputStreamSource attachment = new ByteArrayResource(pdfData);
            helper.addAttachment("MiniStatement.pdf", attachment);
            javaMailSender.send(message);
            System.out.println(" Mini Statement email sent successfully to: " + email);
        } catch (Exception e) {
            System.out.println(" Failed to send Mini Statement email to " + email + ": " + e.getMessage());
        }
    }

    public String sendOtp(String toEmail) {
        if (toEmail == null || toEmail.isEmpty()) {
            System.out.println(" Invalid email address for OTP.");
            return null;
        }
        String otp = generateOtp();
        otpStore.put(toEmail, new OtpDetails(otp, LocalDateTime.now().plusMinutes(5)));
        sendEmail(toEmail, "OTP Confirmation", "Your OTP is: " + otp + ". It is valid for 5 minutes.");
        return otp;
    }

    public boolean verifyOtp(String email, String otp) {
        if (email == null || otp == null) {
            return false;
        }
        OtpDetails otpDetails = otpStore.get(email);
        if (otpDetails == null || !otpDetails.getOtp().equals(otp) || LocalDateTime.now().isAfter(otpDetails.getExpiryTime())) {
            otpStore.remove(email);
            return false;
        }
        otpStore.remove(email);
        return true;
    }

    @Scheduled(fixedRate = 60000)
    public void cleanupExpiredOtps() {
        otpStore.entrySet().removeIf(entry -> LocalDateTime.now().isAfter(entry.getValue().getExpiryTime()));
    }

    public String generateOtp() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

    public void sendEmail(String email, String subject, String messageContent) {
        if (email == null || email.isEmpty()) {
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject(subject);
            message.setText(messageContent);
            javaMailSender.send(message);
            System.out.println(" Email sent successfully to: " + email);
        } catch (Exception e) {
            System.out.println(" Failed to send email to " + email + ": " + e.getMessage());
        }
    }

    public void sendCustomerRegistrationEmail(Customer customer) {
        if (customer == null || customer.getEmail() == null) {
            return;
        }
        String message = String.format(
                "Dear %s,\n\nWelcome to ICICI Bank! Your account has been successfully created.\n" +
                        "Customer ID: %s\n\nThank you for banking with us.\nICICI Bank",
                customer.getFullName(), customer.getCustomerId()
        );
        sendEmail(customer.getEmail(), "Welcome to ICICI Bank!", message);
    }

    public void sendCustomerUpdateEmail(Customer customer, Customer updatedCustomer) {
        if (customer == null || customer.getEmail() == null || customer.getEmail().isEmpty()) {
            System.out.println("Missing customer details. Email not sent.");
            return;
        }
        String subject = "Profile Update Confirmation";
        String message = String.format(
                "Dear %s,\n\n" +
                        "Your account details have been successfully updated.\n\n" +
                        "Updated Details:\n" +
                        "Full Name: %s\n" +
                        "Mobile Number: %s\n" +
                        "Email: %s\n" +
                        "PAN Number: %s\n" +
                        "Date of Birth: %s\n" +
                        "Gender: %s\n" +
                        "Address: %s\n" +
                        "Username: %s\n\n" +
                        "If you did not make this change, please contact our customer support immediately.\n\n" +
                        "Thank you for banking with us,\nICICI Bank \"We are there for you, your trust\"",
                customer.getFullName(),
                customer.getFullName(),
                customer.getMobileNo(),
                customer.getEmail(),
                customer.getPanNo(),
                customer.getDob(),
                customer.getGender(),
                customer.getAddress(),
                customer.getUserName()
        );
        sendEmail(customer.getEmail(), subject, message);
    }

    public void sendTransactionEmail(String email, Long transactionId, LocalDateTime transactionDate,
                                     String transactionType, BigDecimal amount, BigDecimal balanceAfterTransaction,
                                     String transactionMode) {
        if (email == null || transactionId == null || transactionType == null || amount == null
                || transactionDate == null || transactionMode == null || balanceAfterTransaction == null) {
            System.out.println("Missing transaction details. Email not sent.");
            return;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");
        String formattedDate = transactionDate.format(formatter);
        DecimalFormat df = new DecimalFormat("#,##0.00"); // Adds commas & ensures 2 decimal places
        String formattedAmount = "₹" + df.format(amount);
        String formattedBalance = "₹" + df.format(balanceAfterTransaction);
        String message = String.format(
                "Dear Customer,\n\n" +
                        "Your %s transaction of %s was successful.\n" +
                        "Transaction ID: %s\n" +
                        "Transaction Date: %s\n" +
                        "Transaction Mode: %s\n" +
                        "Available Balance: %s\n\n" +
                        "Thank you for banking with us,\nICICI Bank \"We are there for you, your trust\"",
                transactionType, formattedAmount, transactionId, formattedDate, transactionMode, formattedBalance
        );
        sendEmail(email, "Transaction Successful", message);
    }

    private static class OtpDetails {
        private final String otp;
        private final LocalDateTime expiryTime;
        public OtpDetails(String otp, LocalDateTime expiryTime) {
            this.otp = otp;
            this.expiryTime = expiryTime;
        }
        public String getOtp() {
            return otp;
        }
        public LocalDateTime getExpiryTime() {
            return expiryTime;
        }
    }

    public void sendLowBalanceAlert(String email, BigDecimal balance) {
        if (email == null || balance == null) {
            return;
        }
        String message = String.format(
                "Dear Customer,\n\nYour account balance is : ₹%s.\nPlease ensure sufficient funds to avoid transaction failures.\n\nThank you for banking with us,\nICICI Bank",
                balance
        );
        sendEmail(email, "Low Balance Alert", message);
    }

    public void sendAccountCreationEmail(Customer customer, Account account) {
        String message = String.format(
                "Dear %s,\n\nYour new account has been successfully created.\n"
                        + "Account Number: %s\nAccount Type: %s\nBranch: %s\nIFSC Code: %s\nBalance: ₹%s\n\n"
                        + "Thank you for banking with us.\nICICI Bank",
                customer.getFullName(), account.getAccountNumber(), account.getAccountType(),
                account.getBranchName(), account.getIfscCode(), account.getBalance()
        );
        sendEmail(customer.getEmail(), "Welcome to ICICI Bank - Account Created", message);
    }

    public void sendATMCardIssuedEmail(Account account, String maskedCardNumber, LocalDateTime expiryDate) {
        sendEmail(
                account.getCustomer().getEmail(),
                "ICICI Bank - ATM Card Issued",
                "Dear " + account.getCustomer().getFullName() + ",\n\n"
                        + "Your new ATM card has been successfully issued.\n"
                        + "Card Number: " + maskedCardNumber + "\n"
                        + "Expiry Date: " + expiryDate + "\n\n"
                        + "Thank you for banking with us.\nICICI Bank"
        );
    }

    public void sendAccountStatusUpdateEmail(Account updatedAccount) {
        sendEmail(
                updatedAccount.getCustomer().getEmail(),
                "ICICI Bank - Account Status Updated",
                "Dear " + updatedAccount.getCustomer().getFullName() + ",\n\n"
                        + "Your account status has been updated.\n"
                        + "Account Number: " + updatedAccount.getAccountNumber() + "\n"
                        + "Status: " + (updatedAccount.getIsActive() ? "Active" : "Inactive") + "\n\n"
                        + "If you have any concerns, please contact our support team.\n"
                        + "Thank you for banking with us.\nICICI Bank"
        );
    }

    public void sendAccountClosureEmail(Account account) {
        sendEmail(
                account.getCustomer().getEmail(),
                "ICICI Bank - Account Closure Confirmation",
                "Dear " + account.getCustomer().getFullName() + ",\n\n"
                        + "Your account has been successfully closed.\n"
                        + "Account Number: " + account.getAccountNumber() + "\n\n"
                        + "If this was not requested by you, please contact customer support immediately.\n"
                        + "Thank you for banking with us.\nICICI Bank"
        );
    }

    public void sendTransactionAlert(String email, String alertMessage) {
        if (email == null || alertMessage == null || email.isEmpty()) {
            System.out.println("Missing email or alert message. Alert not sent.");
            return;
        }
        String subject = "Alert: Transaction Limit Exceeded";
        String message = String.format(
                "Dear Customer,\n\n" +
                        "We would like to inform you that your daily transaction limit has been exceeded.\n\n" +
                        "Alert: %s\n\n" +
                        "For further assistance, please contact our customer support.\n\n" +
                        "Thank you for banking with us,\nICICI Bank \"We are there for you, your trust\"",
                alertMessage
        );
        sendEmail(email, subject, message);
    }
}

























//
//
//import com.example.banking_application.Entity.Account;
//import com.example.banking_application.Entity.Customer;
//import com.example.banking_application.Entity.Transaction;
//import com.example.banking_application.Repository.TransactionRepository;
//import jakarta.mail.internet.MimeMessage;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.core.io.ByteArrayResource;
//import org.springframework.core.io.InputStreamSource;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.mail.javamail.MimeMessageHelper;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Service;
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.Map;
//import java.util.Random;
//import java.util.concurrent.ConcurrentHashMap;
//
//public interface EmailService {
//
//      void sendMiniStatementEmail(String email, byte[] pdfData) ;
//
//     String sendOtp(String toEmail);
//
//     boolean verifyOtp(String email, String otp);
//
//     void cleanupExpiredOtps();
//
//     String generateOtp();
//      void sendEmail(String email, String subject, String messageContent);
//      void sendTransactionEmail(String email, Long transactionId, String transactionMode);
//      void sendCustomerRegistrationEmail(Customer customer);
//      void sendCustomerUpdateEmail(Customer updatedCustomer);
//      void sendTransactionEmail(String email, Long transactionId, String transactionType, String amount, String transactionDate, String transactionMode, String balanceAfterTransaction);
//
//    void sendTransactionAlert(String email, String dailyTransactionLimitExceeded);
//
//    static class OtpDetails {
//         final String otp;
//         final LocalDateTime expiryTime;
//
//        public OtpDetails(String otp, LocalDateTime expiryTime, String otp1, LocalDateTime expiryTime1) {
//            this.otp = otp1;
//            this.expiryTime = expiryTime1;
//        }
//
//        public String getOtp() {
//            return "";
//        }
//        public LocalDateTime getExpiryTime() {
//            return null;
//        }
//    }
//      void sendLowBalanceAlert(String email, BigDecimal balance);
//}