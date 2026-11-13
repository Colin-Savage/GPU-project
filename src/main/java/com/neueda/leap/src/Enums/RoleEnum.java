package com.neueda.leap.src.Enums;

public enum RoleEnum {
    CUSTOMER("Customer"),
    SUPPORT("Support"),
    OPERATIONS("Operations"),
    COMMERCIAL("Commercial"),
    COMPLIANCE("Compliance");

    private final String label;

    RoleEnum(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

}
