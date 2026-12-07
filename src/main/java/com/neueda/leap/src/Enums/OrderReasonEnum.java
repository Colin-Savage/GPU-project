package com.neueda.leap.src.Enums;

/** Order lifecycle visible to the client (BR-07). */
public enum OrderReasonEnum {
    SIX_INSUFFICIENT_FUNDS("6) Insufficient funds"),
    SEVEN_INSUFFICIENT_HOLDINGS("7) Insufficient holdings"),
    ONE_NONEXISTENT_USER("1) Nonexistent user"),
    THREEA_NONEXISTENT_ITEM("3a) Nonexistent item"),
    THREEB_INSTRUMENT_NOT_TRADEABLE("3b) Instrument not tradable"),
    FOUR_INSUFFICIENT_QUANTITY("4) Insufficient order quantity"),
    FIVE_PRICE_TOO_LOW("5) Price too low"),
    CANCELLED_BY_CUSTOMER("Cancelled by customer"),
    TWO_CUSTOMER_NOT_ACTIVE("2) Customer not active"),
    NOT_A_CUSTOMER("Not a customer"),
    EIGHT_ORDER_ID_NOT_UNIQUE("8) Order ID not unique"),
    DUPLICATE_ORDER_SUSPECTED("Duplicate order suspected");

    private final String label;

    OrderReasonEnum(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
