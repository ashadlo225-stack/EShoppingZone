package com.eshoppingzone.profile.controller;

import com.eshoppingzone.profile.dto.AddressRequest;
import com.eshoppingzone.profile.dto.AddressResponse;
import com.eshoppingzone.profile.dto.ApiResponse;
import com.eshoppingzone.profile.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles/{profileId}/addresses")
@RequiredArgsConstructor
@Tag(name = "Addresses", description = "Endpoints for managing user shipping addresses")
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    @Operation(summary = "Add a new address to a user profile")
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(
            @PathVariable Long profileId,
            @Valid @RequestBody AddressRequest request) {
        AddressResponse response = addressService.addAddress(profileId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Address added", response));
    }

    @GetMapping
    @Operation(summary = "Get all addresses for a user profile")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAddresses(@PathVariable Long profileId) {
        List<AddressResponse> responses = addressService.getAddressesByProfileId(profileId);
        return ResponseEntity.ok(ApiResponse.ok("Addresses retrieved", responses));
    }

    @GetMapping("/{addressId}")
    @Operation(summary = "Get address by ID for a user profile")
    public ResponseEntity<ApiResponse<AddressResponse>> getAddress(
            @PathVariable Long profileId,
            @PathVariable Long addressId) {
        AddressResponse response = addressService.getAddressById(profileId, addressId);
        return ResponseEntity.ok(ApiResponse.ok("Address retrieved", response));
    }

    @PutMapping("/{addressId}")
    @Operation(summary = "Update an address for a user profile")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @PathVariable Long profileId,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request) {
        AddressResponse response = addressService.updateAddress(profileId, addressId, request);
        return ResponseEntity.ok(ApiResponse.ok("Address updated", response));
    }

    @DeleteMapping("/{addressId}")
    @Operation(summary = "Delete an address from a user profile")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @PathVariable Long profileId,
            @PathVariable Long addressId) {
        addressService.deleteAddress(profileId, addressId);
        return ResponseEntity.ok(ApiResponse.ok("Address deleted", null));
    }
}
