package com.neueda.leap.src.DTOs;
import java.security.Timestamp;
import java.util.Objects;

public class OrderDTO{
    private String orderId;
    private int orderLogId;
    private int quoteId;
    private int statusId;
    private Timestamp timestamp;
    private boolean isCustomerAccepted;

    public OrderDTO(String orderId, int orderLogId, int quoteId, int statusId, Timestamp timestamp, boolean isCustomerAccepted) {
        this.orderId = orderId;
        this.orderLogId = orderLogId;
        this.quoteId = quoteId;
        this.statusId = statusId;
        this.timestamp = timestamp;
        this.isCustomerAccepted = isCustomerAccepted;
    }

    // equals() and hashcode()
    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        if (!super.equals(object)) return false;
        OrderDTO orderDTO = (OrderDTO) object;
        return orderLogId == orderDTO.orderLogId && quoteId == orderDTO.quoteId && statusId == orderDTO.statusId && isCustomerAccepted == orderDTO.isCustomerAccepted && java.util.Objects.equals(orderId, orderDTO.orderId) && java.util.Objects.equals(timestamp, orderDTO.timestamp);
    }
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), orderId, orderLogId, quoteId, statusId, timestamp, isCustomerAccepted);
    }

    // getters and setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public int getOrderLogId() {
        return orderLogId;
    }

    public void setOrderLogId(int orderLogId) {
        this.orderLogId = orderLogId;
    }

    public int getQuoteId() {
        return quoteId;
    }

    public void setQuoteId(int quoteId) {
        this.quoteId = quoteId;
    }

    public int getStatusId() {
        return statusId;
    }

    public void setStatusId(int statusId) {
        this.statusId = statusId;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isCustomerAccepted() {
        return isCustomerAccepted;
    }

    public void setCustomerAccepted(boolean customerAccepted) {
        isCustomerAccepted = customerAccepted;
    }
}