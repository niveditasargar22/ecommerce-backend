package com.nivedita.ecommerce.service;
import com.nivedita.ecommerce.dto.request.LoginRequest;
import com.nivedita.ecommerce.dto.response.LoginResponse;
import com.nivedita.ecommerce.exception.InvalidCredentialsException;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

import com.nivedita.ecommerce.dto.request.RegisterUserRequest;

import com.nivedita.ecommerce.repository.UserRepository;
import com.nivedita.ecommerce.security.CustomUserDetailsService;
import com.nivedita.ecommerce.dto.response.RegisterUserResponse;
import com.nivedita.ecommerce.entity.User;
import java.util.Optional;
import com.nivedita.ecommerce.service.JwtService;
import com.nivedita.ecommerce.exception.EmailAlreadyExistsException;
import com.nivedita.ecommerce.enums.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AuthService {
	private static final Logger logger =
	        LoggerFactory.getLogger(AuthService.class);
	private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    
    public AuthService(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CustomUserDetailsService userDetailsService) {

this.userRepository = userRepository;
this.passwordEncoder = passwordEncoder;
this.jwtService = jwtService;
this.userDetailsService = userDetailsService;
}

    public RegisterUserResponse register(RegisterUserRequest request) {

        logger.info("New registration request received for email: {}",
                request.getEmail());

        Optional<User> existingUser =
                userRepository.findByEmail(request.getEmail());

        if (existingUser.isPresent()) {

            logger.warn("Registration failed. Email already exists: {}",
                    request.getEmail());

            throw new EmailAlreadyExistsException(
                    "Email already exists");
        }

        User user = new User();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setRole(Role.ROLE_USER);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        logger.info("Saving new user into database");

        User savedUser = userRepository.save(user);

        logger.info("User registered successfully with id {}",
                savedUser.getId());

        RegisterUserResponse response =
                new RegisterUserResponse();

        response.setId(savedUser.getId());
        response.setFirstName(savedUser.getFirstName());
        response.setLastName(savedUser.getLastName());
        response.setEmail(savedUser.getEmail());
        response.setMessage("User Registered Successfully");

        return response;
    }
    
    public LoginResponse login(LoginRequest request) {

        logger.info("Login request received for email: {}",
                request.getEmail());

        Optional<User> existingUser =
                userRepository.findByEmail(request.getEmail());

        if (existingUser.isEmpty()) {

            logger.error("Login failed. User not found: {}",
                    request.getEmail());

            throw new InvalidCredentialsException(
                    "Invalid Email or Password");
        }

        User user = existingUser.get();

        boolean matched =
                passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword());

        if (!matched) {

            logger.warn("Invalid password for email: {}",
                    request.getEmail());

            throw new InvalidCredentialsException(
                    "Invalid Email or Password");
        }

        logger.info("Generating JWT token for user: {}",
                request.getEmail());

        String token = jwtService.generateToken(user);

        logger.info("Login successful for user: {}",
                request.getEmail());

        LoginResponse response = new LoginResponse();

        response.setToken(token);
        response.setMessage("Login Successful");

        return response;
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}