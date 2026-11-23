package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.RoleEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CustomerRequest{

    String firstName;
    String lastName;
    String email;
    String password;
    RoleEnum role;
    Double cash;

    // remove setters?
    public CustomerRequest() {
    }

    public CustomerRequest(
        @NotBlank (message = "first name is required")
        String firstName, 

        @NotBlank (message = "last name is required")
        String lastName, 

        @NotBlank (message = "email is required")
        String email, 

        @NotBlank (message = "password is required")
        String password, 

        @NotNull (message = "role is required")
        RoleEnum role,

        Double cash) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.cash = cash;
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

    public RoleEnum getRole() {
        return role;
    }

    public void setRole(RoleEnum role) {
        this.role = role;
    }

    public Double getCash(){
        return cash;
    }

    public void setCash(Double cash){
        this.cash = cash;
    }
}
