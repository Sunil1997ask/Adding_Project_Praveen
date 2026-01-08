
package com.example.banking_application.config;

import com.example.banking_application.security.JwtAuthFilter;
import com.example.banking_application.security.UserInfoUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    JwtAuthFilter authFilter;

    @Bean
    public UserDetailsService userDetailsService(){

        return new UserInfoUserDetailsService();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider authenticationProvider=new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService());
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf().disable()
                .authorizeHttpRequests()
                .requestMatchers(
                        "/api/auth/**",
                        "/api/customer/sendOtp",
                        "/api/customer/verifyOtp",
                        "/api/customer/register",
                        "/api/update/{customerId}",
                        "/api/customer/get/{customerId}",
                        "/api/mini-statement",
                        "/api/mini-statement/{accountNumber}",
                        "/swagger-ui/**",        // Allow Swagger UI
                        "/v3/api-docs/**",       // Allow OpenAPI Docs
                        "/swagger-resources/**", // Allow Swagger resources
                        "/webjars/**"            // Allow Swagger assets
                ).permitAll()

                // Secure Account Endpoints
                .requestMatchers(
                        "/api/accounts/create",
                        "/api/accounts/customer/{customerId}",
                        "/api/accounts/update",
                        "api/customer/delete/{customerId}",
                        "/api/accounts/delete/{accountNumber}"
                ).hasAnyAuthority("ROLE_MANAGER", "ROLE_STAFF")

                .requestMatchers(
                        "/api/transactions/deposit",
                        "/api/transactions/withdraw",
                        "/api/transactions/transfer/**",
                        "/api/transactions/history",
                        "/api/transactions/generate-otp"
                ).hasAnyAuthority("ROLE_CUSTOMER","ROLE_STAFF")

                .requestMatchers(

                        "/api/atm/change-pin"
                ).hasAuthority("ROLE_CUSTOMER")
                .anyRequest().authenticated()
                .and()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}



















































//                .requestMatchers(
//                        "/api/accounts/customer/{customerId}"
//                ).hasAuthority("ROLE_CUSTOMER")
//                .requestMatchers(
//                        "/api/accounts/all"
//                ).hasAnyAuthority("ROLE_MANAGER", "ROLE_STAFF")
//                .requestMatchers(
//                        "/api/accounts/customer/**"
//                ).hasAuthority("ROLE_CUSTOMER")
//
//                // Secure Transaction Endpoints
//                .requestMatchers(
//                        "/api/transactions/initiate",
//                        "/api/transactions/verify",
//                        "/api/transactions/history/**",
//                        "/api/transactions/history/date-range"
//                ).hasAnyAuthority("ROLE_CUSTOMER","ROLE_STAFF")
//
//                .requestMatchers(
//                        "/api/loans/apply",
//                        "/api/loans/pay-emi/{loanId}"
//                ).hasAnyAuthority("ROLE_CUSTOMER", "ROLE_STAFF", "ROLE_MANAGER")
//                .requestMatchers(
//                        "/api/customer/delete/{customerId}"
//                ).hasAuthority("ROLE_MANAGER")
//
//                .requestMatchers(
//                        "/api/loans/customer/{customerId}"
//                ).hasAnyAuthority("ROLE_MANAGER", "ROLE_STAFF")





























//package com.example.banking_application.config;
//
//
//import com.example.banking_application.security.JwtAuthFilter;
//import com.example.banking_application.security.UserInfoUserDetailsService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.AuthenticationProvider;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
//import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//@Configuration
//@EnableWebSecurity
//@EnableMethodSecurity
//public class SecurityConfig {
//
//    @Autowired
//    JwtAuthFilter authFilter;
//
//    @Bean
//    public UserDetailsService userDetailsService(){
//
//        return new UserInfoUserDetailsService();
//    }
//
//
//    @Bean
//    public PasswordEncoder passwordEncoder(){
//        return new BCryptPasswordEncoder();
//    }
//    //
//    @Bean
//    public AuthenticationProvider authenticationProvider(){
//        DaoAuthenticationProvider authenticationProvider=new DaoAuthenticationProvider();
//        authenticationProvider.setUserDetailsService(userDetailsService());
//        authenticationProvider.setPasswordEncoder(passwordEncoder());
//        return authenticationProvider;
//    }
//
//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
//        return configuration.getAuthenticationManager();
//    }
//
//
////@Bean
////public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
////    return http.csrf().disable()
////            .authorizeHttpRequests()
////            .requestMatchers(
////                    "/api/auth/**",
////                    "/api/customers/register",
////                    "/api/customers/verify-otp",
////
////                    "/swagger-ui/**",        // Allow Swagger UI
////                    "/v3/api-docs/**",       // Allow OpenAPI Docs
////                    "/swagger-resources/**", // Allow Swagger resources
////                    "/webjars/**"            // Allow Swagger assets
////            ).permitAll()
////            .and()
////            .authorizeHttpRequests()
////            .requestMatchers("/api/auth/**").authenticated()
////            .and()
////            .sessionManagement()
////            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
////            .and()
////            .authenticationProvider(authenticationProvider())
////            .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
////            .build();
////}
//    //above this sepecific for customer allow
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        return http.csrf().disable().authorizeHttpRequests()
//                .requestMatchers(
//                        "/api/auth/**",
//                        "/api/customer/register",
//                        "/api/customer/verifyOtp",
//                        "/api/customer/sendOtp",
//                        "/swagger-ui/**",        // Allow Swagger UI
//                        "/v3/api-docs/**",       // Allow OpenAPI Docs
//                        "/swagger-resources/**", // Allow Swagger resources
//                        "/webjars/**"            // Allow Swagger assets
//                ).permitAll()
//
//                // Secure Account Endpoints
//                .requestMatchers(
//                        "/api/accounts/create",
//                        "/api/accounts/update",
//                        "/api/accounts/delete/**"
//                ).hasAnyAuthority("ROLE_MANAGER", "ROLE_STAFF") // Only Managers & Staff can manage accounts
//
//                .requestMatchers(
//                        "/api/accounts/all"
//                ).hasAnyAuthority("ROLE_MANAGER", "ROLE_STAFF") // Customers can view their accounts
//                .requestMatchers(
//                        "/api/accounts/customer/**"
//                ).hasAuthority("ROLE_CUSTOMER")
//                // Secure Transaction Endpoints
//                .requestMatchers(
//                        "/api/transactions/initiate",
//                        "/api/transactions/verify",
//                        "/api/transactions/history/**",
//                        "/api/transactions/history/date-range"
//                ).hasAnyAuthority("ROLE_CUSTOMER","ROLE_STAFF") // Only customers can perform transactions
//
//                .anyRequest().authenticated()
//                .and()
//                .sessionManagement()
//                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
//                .and()
//                .authenticationProvider(authenticationProvider())
//                .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
//                .build();
//    }
//
//
//}
