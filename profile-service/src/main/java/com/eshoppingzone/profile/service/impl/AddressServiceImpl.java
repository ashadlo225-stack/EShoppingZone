package com.eshoppingzone.profile.service.impl;

import com.eshoppingzone.profile.dto.AddressRequest;
import com.eshoppingzone.profile.dto.AddressResponse;
import com.eshoppingzone.profile.entity.Address;
import com.eshoppingzone.profile.entity.UserProfile;
import com.eshoppingzone.profile.exception.ResourceNotFoundException;
import com.eshoppingzone.profile.mapper.AddressMapper;
import com.eshoppingzone.profile.repository.AddressRepository;
import com.eshoppingzone.profile.repository.UserProfileRepository;
import com.eshoppingzone.profile.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private static final Logger log = LoggerFactory.getLogger(AddressServiceImpl.class);

    private final AddressRepository addressRepository;
    private final UserProfileRepository profileRepository;
    private final AddressMapper addressMapper;

    @Override
    @Transactional
    public AddressResponse addAddress(Long profileId, AddressRequest request) {
        UserProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found with ID: " + profileId));

        Address address = addressMapper.toEntity(request);
        profile.addAddress(address);
        Address savedAddress = addressRepository.save(address);
        log.info("Address ID: {} added for profile ID: {}", savedAddress.getAddressId(), profileId);
        return addressMapper.toResponse(savedAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAddressesByProfileId(Long profileId) {
        if (!profileRepository.existsById(profileId)) {
            throw new ResourceNotFoundException("Profile not found with ID: " + profileId);
        }
        return addressRepository.findByUserProfileProfileId(profileId)
                .stream()
                .map(addressMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddressById(Long profileId, Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with ID: " + addressId));

        if (!address.getUserProfile().getProfileId().equals(profileId)) {
            throw new ResourceNotFoundException("Address does not belong to profile ID: " + profileId);
        }
        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(Long profileId, Long addressId, AddressRequest request) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with ID: " + addressId));

        if (!address.getUserProfile().getProfileId().equals(profileId)) {
            throw new ResourceNotFoundException("Address does not belong to profile ID: " + profileId);
        }

        address.setHouseNumber(request.getHouseNumber());
        address.setStreetName(request.getStreetName());
        address.setColonyName(request.getColonyName());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());

        Address updatedAddress = addressRepository.save(address);
        log.info("Address ID: {} updated for profile ID: {}", addressId, profileId);
        return addressMapper.toResponse(updatedAddress);
    }

    @Override
    @Transactional
    public void deleteAddress(Long profileId, Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with ID: " + addressId));

        if (!address.getUserProfile().getProfileId().equals(profileId)) {
            throw new ResourceNotFoundException("Address does not belong to profile ID: " + profileId);
        }

        UserProfile profile = address.getUserProfile();
        profile.removeAddress(address);
        addressRepository.delete(address);
        log.info("Address ID: {} deleted from profile ID: {}", addressId, profileId);
    }
}
