package com.eshoppingzone.order.entity;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum PaymentMode {
    WALLET,
    CASH_ON_DELIVERY,
    ONLINE_UPI,
    ONLINE_CARD,
    ONLINE_NETBANKING;

    @JsonCreator
    public static PaymentMode fromString(String value) {
        if (value == null || value.trim().isEmpty()) return CASH_ON_DELIVERY;
        String val = value.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        if (val.equals("COD")) return CASH_ON_DELIVERY;
        if (val.equals("UPI")) return ONLINE_UPI;
        if (val.equals("CARD")) return ONLINE_CARD;
        if (val.equals("NETBANKING") || val.equals("NET_BANKING")) return ONLINE_NETBANKING;
        for (PaymentMode mode : values()) {
            if (mode.name().equalsIgnoreCase(val)) {
                return mode;
            }
        }
        return CASH_ON_DELIVERY;
    }
}
