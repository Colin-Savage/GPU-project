package com.neueda.leap.src.Enums;

public enum AccountStatusEnum {

    ACTIVE("Active"),
    SUSPENDED("Suspended"),
    CLOSED("Closed");

    private final String label;

    AccountStatusEnum(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

}
