package com.hades.whitelabel.model.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public enum ApplicationRole {

    /*
     * customer roles
     */
    ROLE_CUSTOMER("ROLE_CUSTOMER"),

    /*
     * manage roles
     */
    ROLE_MANAGE_DEFAULT("ROLE_MANAGE_DEFAULT"),

    // system
    ROLE_INTERNAL_API("ROLE_INTERNAL_API"),
    ;

    private final String value;

    public static List<String> getCustomerRole() {
        return List.of(ROLE_CUSTOMER.toString());
    }

    public static ApplicationRole fromString(String value) {
        try {
            return ApplicationRole.valueOf(value);
        } catch (Exception e) {
            return null;
        }
    }
}
