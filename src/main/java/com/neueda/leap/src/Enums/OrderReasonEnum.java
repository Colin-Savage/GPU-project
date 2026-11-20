package com.neueda.leap.src.Enums;

/** Order lifecycle visible to the client (BR-07). */
public enum OrderReasonEnum {
    ORDER_EXECUTED,
    INSUFFICIENT_FUNDS,
    INSUFFICIENT_HOLDINGS,
    NONEXISTENT_ITEM,
    INSTRUMENT_NOT_TRADEABLE,
    CANCELLED_BY_CUSTOMER,
    CUSTOMER_NOT_ACTIVE,
    NOT_A_CUSTOMER;
}
