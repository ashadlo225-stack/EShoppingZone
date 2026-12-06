package com.eshoppingzone.order.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressDto {
    private Long addressId;
    private String houseNumber;
    private String streetName;
    private String colonyName;
    private String city;
    private String state;
    private String pincode;

    public String toFormattedString() {
        return String.format("%s, %s, %s, %s, %s - %s",
                houseNumber, streetName, colonyName, city, state, pincode);
    }
}
