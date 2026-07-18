package com.nivedita.ecommerce.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.nivedita.ecommerce.dto.request.AddressRequest;
import com.nivedita.ecommerce.dto.response.AddressResponse;
import com.nivedita.ecommerce.entity.Address;
import com.nivedita.ecommerce.entity.User;
import com.nivedita.ecommerce.exception.AddressNotFoundException;
import com.nivedita.ecommerce.repository.AddressRepository;
import com.nivedita.ecommerce.repository.UserRepository;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(
            AddressRepository addressRepository,
            UserRepository userRepository) {

        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    // ==========================
    // Add Address
    // ==========================

    public AddressResponse addAddress(AddressRequest request) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        Address address = new Address();

        address.setUser(user);
        address.setFullName(request.getFullName());
        address.setMobileNumber(request.getMobileNumber());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setCountry(request.getCountry());
        address.setPincode(request.getPincode());
        address.setDefaultAddress(request.getDefaultAddress());

        address = addressRepository.save(address);

        AddressResponse response = new AddressResponse();

        response.setId(address.getId());
        response.setFullName(address.getFullName());
        response.setMobileNumber(address.getMobileNumber());
        response.setAddressLine1(address.getAddressLine1());
        response.setAddressLine2(address.getAddressLine2());
        response.setCity(address.getCity());
        response.setState(address.getState());
        response.setCountry(address.getCountry());
        response.setPincode(address.getPincode());
        response.setDefaultAddress(address.getDefaultAddress());
        response.setMessage("Address added successfully.");

        return response;
    }

    // ==========================
    // Get All Addresses
    // ==========================

    public List<AddressResponse> getAddresses() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        List<Address> addresses =
                addressRepository.findByUser(user);

        List<AddressResponse> responses =
                new ArrayList<>();

        for (Address address : addresses) {

            AddressResponse response =
                    new AddressResponse();

            response.setId(address.getId());
            response.setFullName(address.getFullName());
            response.setMobileNumber(address.getMobileNumber());
            response.setAddressLine1(address.getAddressLine1());
            response.setAddressLine2(address.getAddressLine2());
            response.setCity(address.getCity());
            response.setState(address.getState());
            response.setCountry(address.getCountry());
            response.setPincode(address.getPincode());
            response.setDefaultAddress(address.getDefaultAddress());

            responses.add(response);
        }

        return responses;
    }

    // ==========================
    // Get Address By Id
    // ==========================

    public AddressResponse getAddressById(Long id) {

    	Authentication authentication =
    	        SecurityContextHolder.getContext().getAuthentication();

    	String email = authentication.getName();

    	User user = userRepository.findByEmail(email)
    	        .orElseThrow();

    	Address address =
    	        addressRepository.findByIdAndUser(id, user)
    	                .orElseThrow(() ->
    	                        new AddressNotFoundException(
    	                                "Address not found"));
                        

        AddressResponse response =
                new AddressResponse();

        response.setId(address.getId());
        response.setFullName(address.getFullName());
        response.setMobileNumber(address.getMobileNumber());
        response.setAddressLine1(address.getAddressLine1());
        response.setAddressLine2(address.getAddressLine2());
        response.setCity(address.getCity());
        response.setState(address.getState());
        response.setCountry(address.getCountry());
        response.setPincode(address.getPincode());
        response.setDefaultAddress(address.getDefaultAddress());

        return response;
    }

    // ==========================
    // Update Address
    // ==========================

    public AddressResponse updateAddress(
            Long id,
            AddressRequest request) {

    	Authentication authentication =
    	        SecurityContextHolder.getContext().getAuthentication();

    	String email = authentication.getName();

    	User user = userRepository.findByEmail(email)
    	        .orElseThrow();

    	Address address =
    	        addressRepository.findByIdAndUser(id, user)
    	                .orElseThrow(() ->
    	                        new AddressNotFoundException(
    	                                "Address not found"));
                        

        address.setFullName(request.getFullName());
        address.setMobileNumber(request.getMobileNumber());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setCountry(request.getCountry());
        address.setPincode(request.getPincode());
        address.setDefaultAddress(request.getDefaultAddress());

        address = addressRepository.save(address);

        AddressResponse response =
                new AddressResponse();

        response.setId(address.getId());
        response.setFullName(address.getFullName());
        response.setMobileNumber(address.getMobileNumber());
        response.setAddressLine1(address.getAddressLine1());
        response.setAddressLine2(address.getAddressLine2());
        response.setCity(address.getCity());
        response.setState(address.getState());
        response.setCountry(address.getCountry());
        response.setPincode(address.getPincode());
        response.setDefaultAddress(address.getDefaultAddress());
        response.setMessage("Address updated successfully.");

        return response;
    }

    // ==========================
    // Delete Address
    // ==========================

    public void deleteAddress(Long id) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        Address address =
                addressRepository.findByIdAndUser(id, user)
                        .orElseThrow(() ->
                                new AddressNotFoundException(
                                        "Address not found"));

        addressRepository.delete(address);
    }
    

}