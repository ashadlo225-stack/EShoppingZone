package com.eshoppingzone.profile.service;

import com.eshoppingzone.profile.dto.AddressRequest;
import com.eshoppingzone.profile.dto.AddressResponse;

import java.util.List;

public interface AddressService {
    AddressResponse addAddress(Long profileId, AddressRequest request);
    List<AddressResponse> getAddressesByProfileId(Long profileId);
    AddressResponse getAddressById(Long profileId, Long addressId);
    AddressResponse updateAddress(Long profileId, Long addressId, AddressRequest request);
    void deleteAddress(Long profileId, Long addressId);
}
