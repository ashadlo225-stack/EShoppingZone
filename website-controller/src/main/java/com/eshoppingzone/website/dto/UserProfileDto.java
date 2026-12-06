package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Getter
@Setter
@Builder
public class UserProfileDto {
    private Long profileId;
    private String fullName;
    private String image;
    private String email;
    private Long mobileNumber;
    private String about;
    private LocalDate dateOfBirth;
    private String gender;
    private String role;
    private String accountStatus;
    private String approvalStatus;
    private String availabilityStatus;
    private String vehicleType;
    private String vehicleNumber;
    private String licenseNumber;
    private String deliveryZone;
    private String password;
    private List<AddressDto> addresses;

    public UserProfileDto() {}

    public UserProfileDto(Long profileId, String fullName, String image, String email, Long mobileNumber, String about, LocalDate dateOfBirth, String gender, String role, String accountStatus, String approvalStatus, String availabilityStatus, String vehicleType, String vehicleNumber, String licenseNumber, String deliveryZone, String password, List<AddressDto> addresses) {
        this.profileId = profileId;
        this.fullName = fullName;
        this.image = image;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.about = about;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.role = role;
        this.accountStatus = accountStatus;
        this.approvalStatus = approvalStatus;
        this.availabilityStatus = availabilityStatus;
        this.vehicleType = vehicleType;
        this.vehicleNumber = vehicleNumber;
        this.licenseNumber = licenseNumber;
        this.deliveryZone = deliveryZone;
        this.password = password;
        this.addresses = addresses != null ? addresses : new ArrayList<>();
    }

    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Long getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(Long mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getAbout() { return about; }
    public void setAbout(String about) { this.about = about; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }

    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }

    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getDeliveryZone() { return deliveryZone; }
    public void setDeliveryZone(String deliveryZone) { this.deliveryZone = deliveryZone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public List<AddressDto> getAddresses() { return addresses != null ? addresses : new ArrayList<>(); }
    public void setAddresses(List<AddressDto> addresses) { this.addresses = addresses; }

    public static UserProfileDtoBuilder builder() {
        return new UserProfileDtoBuilder();
    }

    public static class UserProfileDtoBuilder {
        private Long profileId;
        private String fullName;
        private String image;
        private String email;
        private Long mobileNumber;
        private String about;
        private LocalDate dateOfBirth;
        private String gender;
        private String role;
        private String accountStatus;
        private String approvalStatus;
        private String availabilityStatus;
        private String vehicleType;
        private String vehicleNumber;
        private String licenseNumber;
        private String deliveryZone;
        private String password;
        private List<AddressDto> addresses = new ArrayList<>();

        public UserProfileDtoBuilder profileId(Long profileId) { this.profileId = profileId; return this; }
        public UserProfileDtoBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public UserProfileDtoBuilder image(String image) { this.image = image; return this; }
        public UserProfileDtoBuilder email(String email) { this.email = email; return this; }
        public UserProfileDtoBuilder mobileNumber(Long mobileNumber) { this.mobileNumber = mobileNumber; return this; }
        public UserProfileDtoBuilder about(String about) { this.about = about; return this; }
        public UserProfileDtoBuilder dateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; return this; }
        public UserProfileDtoBuilder gender(String gender) { this.gender = gender; return this; }
        public UserProfileDtoBuilder role(String role) { this.role = role; return this; }
        public UserProfileDtoBuilder accountStatus(String accountStatus) { this.accountStatus = accountStatus; return this; }
        public UserProfileDtoBuilder approvalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; return this; }
        public UserProfileDtoBuilder availabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; return this; }
        public UserProfileDtoBuilder vehicleType(String vehicleType) { this.vehicleType = vehicleType; return this; }
        public UserProfileDtoBuilder vehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; return this; }
        public UserProfileDtoBuilder licenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; return this; }
        public UserProfileDtoBuilder deliveryZone(String deliveryZone) { this.deliveryZone = deliveryZone; return this; }
        public UserProfileDtoBuilder password(String password) { this.password = password; return this; }
        public UserProfileDtoBuilder addresses(List<AddressDto> addresses) { this.addresses = addresses; return this; }

        public UserProfileDto build() {
            return new UserProfileDto(profileId, fullName, image, email, mobileNumber, about, dateOfBirth, gender, role, accountStatus, approvalStatus, availabilityStatus, vehicleType, vehicleNumber, licenseNumber, deliveryZone, password, addresses);
        }
    }
}
