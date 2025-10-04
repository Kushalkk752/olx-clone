package com.olx.resale.app.service.integration;

import com.olx.resale.app.entity.BillEntityTest;
import com.olx.resale.app.entity.User;
import com.olx.resale.app.entity.enums.Role;
import com.olx.resale.app.payload.RegistrationRequest;
import com.olx.resale.app.payload.RegistrationResponse;
import com.olx.resale.app.repository.UserRepository;
import com.olx.resale.app.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class UserServiceImplIntegrationTest {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImplIntegrationTest.class);

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private RegistrationRequest registrationRequest;

    @BeforeEach
    public void setUp(){
        log.info("Setting up data");
        userRepository.deleteAll();;

        registrationRequest = new RegistrationRequest();
        registrationRequest.setName("Ajay");
        registrationRequest.setEmail("ajay@gmail.com");
        registrationRequest.setMobileNumber("9898989898");
        registrationRequest.setPassword("Ajay123");
        registrationRequest.setConfirmPassword("Ajay123");
        registrationRequest.setCity("Bengaluru");
        registrationRequest.setState("Karnataka");
        registrationRequest.setCountry("India");
        registrationRequest.setPincode("560029");
        log.info("Setup Completed");
    }

    @Test
    public void testSignUp(){
        log.info("Starting Test SignUp");
        RegistrationResponse response = userService.signUp(registrationRequest, new HashSet<>(Arrays.asList(Role.SELLER, Role.BUYER)));

        assertNotNull(response);
        assertEquals("Ajay", response.getName());
        assertEquals("ajay@gmail.com", response.getEmail());
        assertEquals("9898989898", response.getMobileNumber());
        assertEquals("Bengaluru", response.getCity());
        assertEquals("Karnataka", response.getState());
        assertEquals("India", response.getCountry());
        assertEquals("560029", response.getPincode());

        User savedUser = userRepository.findByEmail("ajay@gmail.com").orElse(null);
        assertNotNull(savedUser);
        assertEquals("Ajay", savedUser.getName());
        log.info("Completed Test SignUp");
    }
}
