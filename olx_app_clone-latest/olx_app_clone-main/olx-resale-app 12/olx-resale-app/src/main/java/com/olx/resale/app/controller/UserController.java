package com.olx.resale.app.controller;

import com.olx.resale.app.entity.enums.Role;
import com.olx.resale.app.payload.*;
import com.olx.resale.app.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Tag(name = "2. User Controller")
@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final Logger log= LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Operation(summary = "Register a new user", description = "This endpoint allows users to sign up with a specified role")
    @PostMapping("/signUp")
    public ResponseEntity<RegistrationResponse> signUp(@Validated @RequestBody RegistrationRequest registrationRequest, @RequestParam("role") Set<Role> role) {

        RegistrationResponse response = userService.signUp(registrationRequest, role);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Welcome message", description = "This endpoint returns a welcome message. Accessible by SELLER, BUYER, ADMIN and GUEST roles")
    @GetMapping("/welcome")
    @PreAuthorize("hasAnyRole('SELLER', 'BUYER', 'ADMIN', 'GUEST')")
    public ResponseEntity<Map<String, String>> welcome(@RequestHeader(value = "X-Role-Guest", required = false) String guestHeader) {
        log.info("Welcome endpoint accessed.");
        Map<String, String> response = new HashMap<>();
        log.info("Returning welcome message.");
        response.put("Message", "Welcome To OLX Resale App");
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Show the current user details")
    @GetMapping("/profile")
    public ResponseEntity<UserDto> profileDetails() {
        log.info("Fetching profile details for authenticated user.");
        UserDto user = userService.getProfileDetails();
        log.info("Profile details retrieved successfully for user: {}",user.getEmail());
        return ResponseEntity.ok(user);
    }

}
