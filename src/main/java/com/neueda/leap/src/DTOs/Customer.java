package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.RoleEnum;

import java.sql.Timestamp;

public class Customer {

    private int clientId;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private Timestamp createdAt;
    private AccountStatusEnum accountStatus;
    //private double riskLimit = 0;
    //private Portfolio portfolio = new Portfolio();
    private RoleEnum role;
    private java.math.BigDecimal cash = java.math.BigDecimal.ZERO;

    //NEED TO UPDATE THE DB AND THE CONSTRUCTOR WITH RISK LIMIT
    public Customer(int clientId, String firstName, String lastName, String email, String password, RoleEnum role, Timestamp createdAt, AccountStatusEnum accountStatus) {
        this.clientId = clientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.createdAt = createdAt;
        this.accountStatus = accountStatus;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    // public void setPortfolio(Portfolio portfolio) {
    //     this.portfolio = portfolio;
    // }

    // public void setRiskLimit(double riskLimit) {
    //     this.riskLimit = riskLimit;
    // }

    public AccountStatusEnum getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(AccountStatusEnum accountStatus) {
        this.accountStatus = accountStatus;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getClientId() {
        return clientId;
    }

    // public Portfolio getPortfolio() {return portfolio;}

    // public double getRiskLimit() {return riskLimit;}


    public java.math.BigDecimal getCash() {
        return cash;
    }

    public void setCash(java.math.BigDecimal cash) {
        this.cash = cash;
    }

    public RoleEnum getRole() {
        return role;
    }

    public void setRole(RoleEnum role) {
        this.role = role;
    }
}
