package com.example.banking_application.Entity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "customer")
public class Customer {
    @Id
    private String customerId;
    private String fullName;
    private String mobileNo;
    private String email;
    private String panNo;
    private LocalDate dob;
    private String gender;
    private String address;
    private String userName;
    private String password;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

}


































//    @OneToOne(cascade = CascadeType.ALL)
//    @JoinColumn(name = "user_info_id", referencedColumnName = "id")
//    private UserInfo userInfo;

//    public Long getCustomerId() {
//        return customerId;
//    }
//
//    public void setCustomerId(Long customerId) {
//        this.customerId = customerId;
//    }
//
//    public String getFullName() {
//        return fullName;
//    }
//
//    public void setFullName(String fullName) {
//        this.fullName = fullName;
//    }
//
//    public String getMobileNo() {
//        return mobileNo;
//    }
//
//    public void setMobileNo(String mobileNo) {
//        this.mobileNo = mobileNo;
//    }
//
//    public String getEmail() {
//        return email;
//    }
//
//    public void setEmail(String email) {
//        this.email = email;
//    }
//
//    public String getPanNo() {
//        return panNo;
//    }
//
//    public void setPanNo(String panNo) {
//        this.panNo = panNo;
//    }
//
//    public LocalDate getDob() {
//        return dob;
//    }
//
//    public void setDob(LocalDate dob) {
//        this.dob = dob;
//    }
//
//    public String getGender() {
//        return gender;
//    }
//
//    public void setGender(String gender) {
//        this.gender = gender;
//    }
//
//    public String getAddress() {
//        return address;
//    }
//
//    public void setAddress(String address) {
//        this.address = address;
//    }
//
//    public String getUserName() {
//        return userName;
//    }
//
//    public void setUserName(String userName) {
//        this.userName = userName;
//    }
//
//    public String getPassword() {
//        return password;
//    }
//
//    public void setPassword(String password) {
//        this.password = password;
//    }
//
//    public LocalDateTime getCreatedAt() {
//        return createdAt;
//    }
//
//    public void setCreatedAt(LocalDateTime createdAt) {
//        this.createdAt = createdAt;
//    }
//
//    public LocalDateTime getUpdatedAt() {
//        return updatedAt;
//    }
//
//    public void setUpdatedAt(LocalDateTime updatedAt) {
//        this.updatedAt = updatedAt;
//    }
//
//    public Customer(Long customerId, String fullName, String mobileNo, String email, String panNo, LocalDate dob, String gender, String address, String userName, String password, LocalDateTime createdAt, LocalDateTime updatedAt) {
//        this.customerId = customerId;
//        this.fullName = fullName;
//        this.mobileNo = mobileNo;
//        this.email = email;
//        this.panNo = panNo;
//        this.dob = dob;
//        this.gender = gender;
//        this.address = address;
//        this.userName = userName;
//        this.password = password;
//        this.createdAt = createdAt;
//        this.updatedAt = updatedAt;
//    }
//
//    @Override
//    public String toString() {
//        return "Customer{" +
//                "customerId=" + customerId +
//                ", fullName='" + fullName + '\'' +
//                ", mobileNo='" + mobileNo + '\'' +
//                ", email='" + email + '\'' +
//                ", panNo='" + panNo + '\'' +
//                ", dob=" + dob +
//                ", gender='" + gender + '\'' +
//                ", address='" + address + '\'' +
//                ", userName='" + userName + '\'' +
//                ", password='" + password + '\'' +
//                ", createdAt=" + createdAt +
//                ", updatedAt=" + updatedAt +
//                '}';
//    }
//
//    public Customer() {
//    }
//
//    public String getName() {
//        return "";
//    }
//
//    public String getId() {
//        return "";
//    }