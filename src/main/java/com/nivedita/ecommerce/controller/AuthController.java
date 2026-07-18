package com.nivedita.ecommerce.controller;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.ResponseEntity;

import com.nivedita.ecommerce.dto.request.RegisterUserRequest;
import com.nivedita.ecommerce.dto.response.RegisterUserResponse;
import com.nivedita.ecommerce.service.AuthService;
import com.nivedita.ecommerce.dto.request.LoginRequest;
import com.nivedita.ecommerce.dto.response.LoginResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public RegisterUserResponse register(@Valid @RequestBody RegisterUserRequest request){

        return authService.register(request);

    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {

        return authService.login(request);

    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        org.springframework.security.core.Authentication authentication = 
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || 
            authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            return ResponseEntity.status(401).body(java.util.Map.of("message", "Unauthorized"));
        }
        String email = authentication.getName();
        java.util.Optional<com.nivedita.ecommerce.entity.User> userOpt = authService.getUserByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(java.util.Map.of("message", "User not found"));
        }
        com.nivedita.ecommerce.entity.User user = userOpt.get();
        java.util.Map<String, Object> userMap = new java.util.HashMap<>();
        userMap.put("id", user.getId());
        userMap.put("username", user.getFirstName() + " " + user.getLastName());
        userMap.put("email", user.getEmail());
        userMap.put("mobile", "");
        userMap.put("company", user.getRole() == com.nivedita.ecommerce.enums.Role.ROLE_ADMIN ? "ADMIN" : "USER");
        
        return ResponseEntity.ok(java.util.Map.of("user", userMap));
    }
}