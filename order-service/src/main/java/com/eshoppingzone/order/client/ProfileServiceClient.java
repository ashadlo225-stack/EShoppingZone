package com.eshoppingzone.order.client;

import com.eshoppingzone.order.dto.ApiResponse;
import com.eshoppingzone.order.dto.client.AddressDto;
import com.eshoppingzone.order.dto.client.UserProfileDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "profile-service", url = "${services.profile-service.url:http://localhost:8081}")
public interface ProfileServiceClient {

    @GetMapping("/api/profiles/{id}")
    ApiResponse<UserProfileDto> getProfileById(@PathVariable("id") Long id);

    @GetMapping("/api/profiles/{profileId}/addresses/{addressId}")
    ApiResponse<AddressDto> getAddressById(
            @PathVariable("profileId") Long profileId,
            @PathVariable("addressId") Long addressId);
}
