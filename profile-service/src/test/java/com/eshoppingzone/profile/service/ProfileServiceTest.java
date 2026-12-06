package com.eshoppingzone.profile.service;

import com.eshoppingzone.profile.dto.UserProfileRequest;
import com.eshoppingzone.profile.dto.UserProfileResponse;
import com.eshoppingzone.profile.entity.Role;
import com.eshoppingzone.profile.entity.UserProfile;
import com.eshoppingzone.profile.exception.DuplicateResourceException;
import com.eshoppingzone.profile.exception.ResourceNotFoundException;
import com.eshoppingzone.profile.mapper.AddressMapper;
import com.eshoppingzone.profile.mapper.ProfileMapper;
import com.eshoppingzone.profile.repository.UserProfileRepository;
import com.eshoppingzone.profile.service.impl.ProfileServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private UserProfileRepository profileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Spy
    private AddressMapper addressMapper = new AddressMapper();

    @Spy
    @InjectMocks
    private ProfileMapper profileMapper;

    private ProfileServiceImpl profileService;

    @BeforeEach
    void setUp() {
        profileService = new ProfileServiceImpl(profileRepository, profileMapper, passwordEncoder);
    }

    @Test
    @DisplayName("Should create customer profile successfully")
    void shouldCreateCustomerProfile() {
        UserProfileRequest request = UserProfileRequest.builder()
                .fullName("John Doe")
                .email("john@example.com")
                .mobileNumber(9988776655L)
                .password("password123")
                .build();

        UserProfile savedEntity = UserProfile.builder()
                .profileId(1L)
                .fullName("John Doe")
                .email("john@example.com")
                .mobileNumber(9988776655L)
                .role(Role.CUSTOMER)
                .password("encoded_pass")
                .build();

        when(profileRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(profileRepository.existsByMobileNumber(9988776655L)).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded_pass");
        when(profileRepository.save(any(UserProfile.class))).thenReturn(savedEntity);

        UserProfileResponse response = profileService.addNewCustomerProfile(request);

        assertNotNull(response);
        assertEquals("John Doe", response.getFullName());
        assertEquals(Role.CUSTOMER, response.getRole());
        verify(profileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException on duplicate email")
    void shouldThrowDuplicateEmail() {
        UserProfileRequest request = UserProfileRequest.builder()
                .email("existing@example.com")
                .build();

        when(profileRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> profileService.addNewCustomerProfile(request));
        verify(profileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    @DisplayName("Should find profile by ID")
    void shouldFindProfileById() {
        UserProfile profile = UserProfile.builder()
                .profileId(10L)
                .fullName("Jane Doe")
                .email("jane@example.com")
                .role(Role.CUSTOMER)
                .build();

        when(profileRepository.findById(10L)).thenReturn(Optional.of(profile));

        UserProfileResponse response = profileService.getByProfileId(10L);

        assertNotNull(response);
        assertEquals("Jane Doe", response.getFullName());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when profile ID missing")
    void shouldThrowWhenProfileNotFound() {
        when(profileRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> profileService.getByProfileId(999L));
    }
}
