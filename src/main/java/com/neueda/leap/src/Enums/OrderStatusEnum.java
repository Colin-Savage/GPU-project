package com.neueda.leap.src.Enums;

/** Order lifecycle visible to the client (BR-07). */
public enum OrderStatusEnum {
    SUBMITTED,
    ACCEPTED,
    FILLED,
    REJECTED;

    public boolean canTransitionTo(OrderStatusEnum next) {
        return switch (this) {
            case SUBMITTED -> next == ACCEPTED || next == REJECTED;
            case ACCEPTED -> next == FILLED || next == REJECTED;
            case FILLED, REJECTED -> false;
        };
    }
}
