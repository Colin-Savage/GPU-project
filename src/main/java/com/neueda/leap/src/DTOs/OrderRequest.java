package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.OrderSideEnum;

import jakarta.validation.constraints.Positive;

public record OrderRequest(

    @Positive 
    int userId, 

    @Positive
    int instrumentId, 

    OrderSideEnum side,

    @Positive 
    int quantity,

    @Positive 
    double price
){}