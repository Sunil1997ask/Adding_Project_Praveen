package com.example.banking_application.Controller;
import com.example.banking_application.DTO.AuthRequest;
import com.example.banking_application.Entity.UserInfo;
import com.example.banking_application.Service.UserInfoService;
import com.example.banking_application.security.JwtImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtImpl jwt;

    @Autowired
    private UserInfoService userInfoService;

    public AuthController(AuthenticationManager authenticationManager, JwtImpl jwt) {
        this.authenticationManager = authenticationManager;
        this.jwt = jwt;
    }

    @PostMapping("/new")
    public String addNewUser(@RequestBody UserInfo userInfo){
        return userInfoService.addUser(userInfo);
    }

    @PostMapping("/authenticate")
    public String authenticateAndGetToken(@RequestBody AuthRequest authRequest) {
        Authentication authentication = authenticationManager.authenticate(new
                UsernamePasswordAuthenticationToken(authRequest.getUserName(), authRequest.getPassword()));
        if (authentication.isAuthenticated()) {
            return jwt.generateToken(authRequest.getUserName());

        } else {
            throw new UsernameNotFoundException("Invalid User Request");
        }
    }

}


