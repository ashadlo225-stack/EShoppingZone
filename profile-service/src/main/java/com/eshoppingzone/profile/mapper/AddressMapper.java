package com.eshoppingzone.profile.mapper;

import com.eshoppingzone.profile.dto.AddressRequest;
import com.eshoppingzone.profile.dto.AddressResponse;
import com.eshoppingzone.profile.entity.Address;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {

    public Address toEntity(AddressRequest request) {
        if (request == null) return null;
        return Address.builder()
                .houseNumber(request.getHouseNumber())
                .streetName(request.getStreetName())
                .colonyName(request.getColonyName())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .build();
    }

    public AddressResponse toResponse(Address address) {
        if (address == null) return null;
        return AddressResponse.builder()
                .addressId(address.getAddressId())
                .houseNumber(address.getHouseNumber())
                .streetName(address.getStreetName())
                .colonyName(address.getColonyName())
                .city(address.getCity())
                .state(address.getState())
                .pincode(address.getPincode())
                .build();
    }
}
