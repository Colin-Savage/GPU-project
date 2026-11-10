package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Domain.Portfolio;
import com.neueda.leap.src.Enums.AccountStatusEnum;

import java.sql.Timestamp;

public class Customer {

    private String clientId;
    private String email;
    private String password;
    private Timestamp createdAt;
    private AccountStatusEnum accountStatus;
    private double riskLimit = 0;
    private Portfolio portfolio = new Portfolio();

    //NEED TO UPDATE THE DB AND THE CONSTRUCTOR WITH RISK LIMIT
    public Customer(String clientId, String email, String password, Timestamp createdAt, AccountStatusEnum accountStatus) {
        this.clientId = clientId;
        this.email = email;
        this.password = password;
        this.createdAt = createdAt;
        this.accountStatus = accountStatus;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public void setPortfolio(Portfolio portfolio) {
        this.portfolio = portfolio;
    }

    public void setRiskLimit(double riskLimit) {
        this.riskLimit = riskLimit;
    }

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

    public String getClientId() {
        return clientId;
    }

    public Portfolio getPortfolio() {return portfolio;}

    public double getRiskLimit() {return riskLimit;}
}
