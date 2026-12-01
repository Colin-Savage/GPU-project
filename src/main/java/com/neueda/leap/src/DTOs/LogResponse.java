package com.neueda.leap.src.DTOs;

import java.sql.Timestamp;

import com.neueda.leap.src.Enums.OrderReasonEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;

public class LogResponse {
    private int orderLogId;
    private int userId;
    private int instrumentId;
    private OrderStatusEnum status;
    private String reason;
    private OrderSideEnum side;
    private int quantity;
    private Timestamp submittedAt;
    private Timestamp executedAt;
    private double price;

    public LogResponse(int orderLogId, int userId, int instrumentId, OrderStatusEnum status, OrderReasonEnum reason, OrderSideEnum side, int quantity, Timestamp submittedAt, Timestamp executedAt, double price) {
        this.orderLogId = orderLogId;
        this.userId = userId;
        this.instrumentId = instrumentId;
        this.status = status;
        if (reason == null){
            this.reason = "";
        } else {
            this.reason = reason.getLabel();
        }
        this.side = side;
        this.quantity = quantity;
        this.submittedAt = submittedAt;
        this.executedAt = executedAt;
        this.price = price;
    }

    public int getOrderLogId() {
        return orderLogId;
    }

    public void setOrderLogId(int orderLogId) {
        this.orderLogId = orderLogId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getInstrumentId() {
        return instrumentId;
    }

    public void setInstrumentId(int instrumentId) {
        this.instrumentId = instrumentId;
    }

    public OrderStatusEnum getStatus() {
        return status;
    }

    public void setStatus(OrderStatusEnum status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(OrderReasonEnum reason) {
        if (reason == null){
            this.reason = "";
        } else {
            this.reason = reason.getLabel();
        }
    }

    public OrderSideEnum getSide() {
        return side;
    }

    public void setSide(OrderSideEnum side) {
        this.side = side;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Timestamp getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Timestamp subittedAt) {
        this.submittedAt = subittedAt;
    }

    public Timestamp getExecutedAt() {
        return executedAt;
    }

    public void setExecutedAt(Timestamp executedAt) {
        this.executedAt = executedAt;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
