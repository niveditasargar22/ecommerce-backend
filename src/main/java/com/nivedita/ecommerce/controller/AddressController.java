package com.nivedita.ecommerce.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.nivedita.ecommerce.dto.request.AddressRequest;
import com.nivedita.ecommerce.dto.response.AddressResponse;
import com.nivedita.ecommerce.service.AddressService;

import jakarta.validation.Valid;

@RestController
@RequestMapping({"/api/v1/address", "/api/v1/addresses"})
@Validated
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public AddressResponse addAddress(
            @Valid @RequestBody AddressRequest request) {

        return addressService.addAddress(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public List<AddressResponse> getAddresses() {

        return addressService.getAddresses();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public AddressResponse getAddressById(
            @PathVariable Long id) {

        return addressService.getAddressById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public AddressResponse updateAddress(
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest request) {

        return addressService.updateAddress(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public String deleteAddress(
            @PathVariable Long id) {

        addressService.deleteAddress(id);

        return "Address deleted successfully.";
    }
}