package com.neueda.leap.src.DTOs;
import java.security.Timestamp;
import java.util.Objects;

import com.neueda.leap.src.Enums.AccountStatusEnum;

public class CustomerDTO {
    private int customerId;
    private String email;
    private String password;
    private Timestamp createdAt;
    private AccountStatusEnum accountStatus;

    public CustomerDTO(int customerId, String email, String password, Timestamp createdAt, AccountStatusEnum accountStatus){
        this.customerId = customerId;
        this.email = email;
        this.password = password;
        this.createdAt = createdAt;
        this.accountStatus = accountStatus;
    }
    

    // equals and hashCode methods
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        CustomerDTO that = (CustomerDTO) o;
        return Objects.equals(customerId, that.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId);
    }


    // getter and setter methods
    public int getCustomerId(){
        return customerId;
    }

    public void setCustomerId(int customerId){
        this.customerId = customerId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public AccountStatusEnum getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(AccountStatusEnum accountStatus) {
        this.accountStatus = accountStatus;
    }

}
