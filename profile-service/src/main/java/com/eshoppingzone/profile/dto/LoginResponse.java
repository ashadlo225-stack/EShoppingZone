package com.eshoppingzone.profile.dto;

import com.eshoppingzone.profile.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private boolean success;
    private String message;
    private String token;
    private Long profileId;
    private String fullName;
    private String email;
    private Role role;
}
