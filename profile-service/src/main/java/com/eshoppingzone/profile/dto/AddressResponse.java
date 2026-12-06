package com.eshoppingzone.profile.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {
    private Long addressId;
    private String houseNumber;
    private String streetName;
    private String colonyName;
    private String city;
    private String state;
    private String pincode;
}
