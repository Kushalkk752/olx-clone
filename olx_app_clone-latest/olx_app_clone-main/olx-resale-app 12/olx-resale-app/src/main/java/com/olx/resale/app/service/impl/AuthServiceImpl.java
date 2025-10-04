package com.olx.resale.app.service.impl;

import com.olx.resale.app.entity.User;
import com.olx.resale.app.payload.LoginRequest;
import com.olx.resale.app.payload.LoginResponse;
import com.olx.resale.app.service.AuthService;
import com.olx.resale.app.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authenticate = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmailOrMobileNumber(), loginRequest.getPassword()));
        User user = (User) authenticate.getPrincipal();
        String token = jwtService.generateToken(user);

        LoginResponse response = new LoginResponse();
        response.setType("JWT");
        response.setToken(token);

        return response;
    }
}
