package com.neueda.leap.src.Enums;

/** Order lifecycle visible to the client (BR-07). */
public enum OrderReasonEnum {
    SIX_INSUFFICIENT_FUNDS("Insufficient funds"),
    SEVEN_INSUFFICIENT_HOLDINGS("Insufficient holdings"),
    ONE_NONEXISTENT_USER("Nonexistent user"),
    THREEA_NONEXISTENT_ITEM("Nonexistent item"),
    THREEB_INSTRUMENT_NOT_TRADEABLE("Instrument not tradable"),
    FOUR_INSUFFICIENT_QUANTITY("Insufficient order quantity"),
    FIVE_PRICE_TOO_LOW("Price too low"),
    CANCELLED_BY_CUSTOMER("Cancelled by customer"),
    TWO_CUSTOMER_NOT_ACTIVE("Customer not active"),
    NOT_A_CUSTOMER("Not a customer"),
    EIGHT_ORDER_ID_NOT_UNIQUE("Order ID not unique"),
    DUPLICATE_ORDER_SUSPECTED("Duplicate order suspected");

    private final String label;

    OrderReasonEnum(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
