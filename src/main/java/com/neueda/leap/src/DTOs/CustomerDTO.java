package com.neueda.leap.src.DTOs;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.neueda.leap.src.Enums.AccountStatusEnum;

public class CustomerDTO {
    private UUID customerId;   // same id type as clientId in orders, ledger and portfolio
    private String email;
    private String password;
    private Instant createdAt;
    private AccountStatusEnum accountStatus;

    public CustomerDTO(UUID customerId, String email, String password, Instant createdAt, AccountStatusEnum accountStatus){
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
    public UUID getCustomerId(){
        return customerId;
    }

    public void setCustomerId(UUID customerId){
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public AccountStatusEnum getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(AccountStatusEnum accountStatus) {
        this.accountStatus = accountStatus;
    }

}
