package com.eshoppingzone.profile.dto;

import com.eshoppingzone.profile.entity.Role;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    private String image;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotNull(message = "Mobile number is required")
    @Min(value = 1000000000L, message = "Mobile number must be at least 10 digits")
    @Max(value = 9999999999L, message = "Mobile number must be at most 10 digits")
    private Long mobileNumber;

    private String about;

    private LocalDate dateOfBirth;

    private String gender;

    private Role role;

    @jakarta.validation.constraints.Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$", message = "Password must be at least 8 characters and contain a letter and a digit")
    private String password;

    private List<AddressRequest> addresses;
    private com.eshoppingzone.profile.entity.AvailabilityStatus availabilityStatus;
    private String vehicleType;
    private String vehicleNumber;
    private String licenseNumber;
    private String deliveryZone;
}
