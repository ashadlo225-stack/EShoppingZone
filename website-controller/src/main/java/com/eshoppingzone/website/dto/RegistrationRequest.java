package com.eshoppingzone.website.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Data
@Getter
@Setter
@Builder
public class RegistrationRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    private String image;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotNull(message = "Mobile number is required")
    @Min(value = 1000000000L, message = "Mobile number must be 10 digits")
    @Max(value = 9999999999L, message = "Mobile number must be 10 digits")
    private Long mobileNumber;

    private String about;

    private LocalDate dateOfBirth;

    private String gender;

    @NotBlank(message = "Password is required")
    @jakarta.validation.constraints.Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$", message = "Password must be at least 8 characters and contain a letter and a digit")
    private String password;

    private String role; // CUSTOMER, MERCHANT, DELIVERY_AGENT

    public RegistrationRequest() {}

    public RegistrationRequest(String fullName, String image, String email, Long mobileNumber, String about, LocalDate dateOfBirth, String gender, String password, String role) {
        this.fullName = fullName;
        this.image = image;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.about = about;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.password = password;
        this.role = role;
    }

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

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public static RegistrationRequestBuilder builder() {
        return new RegistrationRequestBuilder();
    }

    public static class RegistrationRequestBuilder {
        private String fullName;
        private String image;
        private String email;
        private Long mobileNumber;
        private String about;
        private LocalDate dateOfBirth;
        private String gender;
        private String password;
        private String role;

        public RegistrationRequestBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public RegistrationRequestBuilder image(String image) { this.image = image; return this; }
        public RegistrationRequestBuilder email(String email) { this.email = email; return this; }
        public RegistrationRequestBuilder mobileNumber(Long mobileNumber) { this.mobileNumber = mobileNumber; return this; }
        public RegistrationRequestBuilder about(String about) { this.about = about; return this; }
        public RegistrationRequestBuilder dateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; return this; }
        public RegistrationRequestBuilder gender(String gender) { this.gender = gender; return this; }
        public RegistrationRequestBuilder password(String password) { this.password = password; return this; }
        public RegistrationRequestBuilder role(String role) { this.role = role; return this; }

        public RegistrationRequest build() {
            return new RegistrationRequest(fullName, image, email, mobileNumber, about, dateOfBirth, gender, password, role);
        }
    }
}
