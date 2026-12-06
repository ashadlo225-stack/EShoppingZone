package com.eshoppingzone.website.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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

    @NotBlank(message = "House number is required")
    private String houseNumber;

    @NotBlank(message = "Street name is required")
    private String streetName;

    @NotBlank(message = "Colony name is required")
    private String colonyName;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Pincode must be 6 digits")
    private String pincode;

    public String toFormattedString() {
        return String.format("%s, %s, %s, %s, %s - %s",
                houseNumber, streetName, colonyName, city, state, pincode);
    }
}
