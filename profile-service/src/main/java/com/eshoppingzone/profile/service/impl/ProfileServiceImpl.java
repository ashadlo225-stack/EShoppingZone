package com.eshoppingzone.profile.service.impl;

import com.eshoppingzone.profile.dto.UserProfileRequest;
import com.eshoppingzone.profile.dto.UserProfileResponse;
import com.eshoppingzone.profile.entity.Role;
import com.eshoppingzone.profile.entity.UserProfile;
import com.eshoppingzone.profile.exception.DuplicateResourceException;
import com.eshoppingzone.profile.exception.ResourceNotFoundException;
import com.eshoppingzone.profile.mapper.ProfileMapper;
import com.eshoppingzone.profile.repository.UserProfileRepository;
import com.eshoppingzone.profile.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private static final Logger log = LoggerFactory.getLogger(ProfileServiceImpl.class);

    private final UserProfileRepository profileRepository;
    private final ProfileMapper profileMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserProfileResponse addNewCustomerProfile(UserProfileRequest request) {
        return createProfile(request, Role.CUSTOMER);
    }

    @Override
    @Transactional
    public UserProfileResponse addNewMerchantProfile(UserProfileRequest request) {
        return createProfile(request, Role.MERCHANT);
    }

    @Override
    @Transactional
    public UserProfileResponse addNewDeliveryProfile(UserProfileRequest request) {
        return createProfile(request, Role.DELIVERY_AGENT);
    }

    @Override
    @Transactional
    public UserProfileResponse createProfile(UserProfileRequest request, Role role) {
        log.info("Creating new user profile for email: {} with role: {}", request.getEmail(), role);

        if (profileRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + request.getEmail());
        }

        if (request.getMobileNumber() != null && profileRepository.existsByMobileNumber(request.getMobileNumber())) {
            throw new DuplicateResourceException("Mobile number already registered: " + request.getMobileNumber());
        }

        UserProfile userProfile = profileMapper.toEntity(request);
        userProfile.setRole(role != null ? role : Role.CUSTOMER);

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            userProfile.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        UserProfile savedProfile = profileRepository.save(userProfile);
        log.info("Profile created successfully with ID: {}", savedProfile.getProfileId());
        return profileMapper.toResponse(savedProfile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfileResponse> getAllProfiles() {
        return profileRepository.findAll()
                .stream()
                .map(profileMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getByProfileId(Long id) {
        UserProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found with ID: " + id));
        return profileMapper.toResponse(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getByEmail(String email) {
        UserProfile profile = profileRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found with email: " + email));
        return profileMapper.toResponse(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse findByMobileNo(Long mobileNumber) {
        UserProfile profile = profileRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found with mobile: " + mobileNumber));
        return profileMapper.toResponse(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfileResponse> getProfilesByRole(Role role) {
        return profileRepository.findByRole(role)
                .stream()
                .map(profileMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(Long id, UserProfileRequest request) {
        UserProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found with ID: " + id));

        // Check if updating email conflicts with another user
        if (!profile.getEmail().equalsIgnoreCase(request.getEmail()) &&
                profileRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already in use: " + request.getEmail());
        }

        // Check if updating mobile conflicts with another user
        if (request.getMobileNumber() != null && !request.getMobileNumber().equals(profile.getMobileNumber()) &&
                profileRepository.existsByMobileNumber(request.getMobileNumber())) {
            throw new DuplicateResourceException("Mobile number already in use: " + request.getMobileNumber());
        }

        profile.setFullName(request.getFullName());
        profile.setEmail(request.getEmail());
        profile.setMobileNumber(request.getMobileNumber());
        profile.setImage(request.getImage());
        profile.setAbout(request.getAbout());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());

        if (request.getAvailabilityStatus() != null) {
            profile.setAvailabilityStatus(request.getAvailabilityStatus());
        }
        if (request.getVehicleType() != null) {
            profile.setVehicleType(request.getVehicleType());
        }
        if (request.getVehicleNumber() != null) {
            profile.setVehicleNumber(request.getVehicleNumber());
        }
        if (request.getLicenseNumber() != null) {
            profile.setLicenseNumber(request.getLicenseNumber());
        }
        if (request.getDeliveryZone() != null) {
            profile.setDeliveryZone(request.getDeliveryZone());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            profile.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        UserProfile updatedProfile = profileRepository.save(profile);
        log.info("Profile ID: {} updated successfully", id);
        return profileMapper.toResponse(updatedProfile);
    }

    @Override
    @Transactional
    public UserProfileResponse updateRole(Long id, Role role) {
        UserProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found with ID: " + id));
        profile.setRole(role);
        UserProfile updated = profileRepository.save(profile);
        log.info("Profile ID: {} role updated successfully to: {}", id, role);
        return profileMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void changePassword(Long id, com.eshoppingzone.profile.dto.ChangePasswordRequest request) {
        UserProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found with ID: " + id));

        if (!passwordEncoder.matches(request.getOldPassword(), profile.getPassword())) {
            throw new com.eshoppingzone.profile.exception.InvalidRequestException("Current password does not match.");
        }

        profile.setPassword(passwordEncoder.encode(request.getNewPassword()));
        profileRepository.save(profile);
        log.info("Password successfully changed for profile ID: {}", id);
    }

    @Override
    @Transactional
    public void deleteProfile(Long id) {
        if (!profileRepository.existsById(id)) {
            throw new ResourceNotFoundException("Profile not found with ID: " + id);
        }
        profileRepository.deleteById(id);
        log.info("Profile ID: {} deleted successfully", id);
    }
}
