package com.example.banking_application.Service;
import com.example.banking_application.Entity.UserInfo;
import com.example.banking_application.Repository.UserInfoRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserInfoService {

    @Autowired
    private UserInfoRepo userInfoRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JavaMailSender emailSender;

    public String addUser(UserInfo userInfo) {
        userInfo.setPassword(passwordEncoder.encode(userInfo.getPassword()));
        userInfoRepo.save(userInfo);
        sendRegistrationEmail(userInfo.getEmail());
        return "User registered successfully!";
    }
    private void sendRegistrationEmail(String userEmail) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(userEmail);
        message.setSubject("Registration Successful");
        message.setText("Dear User,\n\nYour registration has been successfully completed.\n\nThank you for choosing our service!");
        emailSender.send(message);
    }
}


