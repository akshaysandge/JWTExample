package com.jwt.example.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import com.jwt.example.dto.JWTRequest;
import com.jwt.example.dto.JWTResponse;
import com.jwt.example.security.JwtHelper;

@Service
public class AuthenticationService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtHelper jwtHelper;

    public JWTResponse login(JWTRequest request) throws Exception {
        // Authenticate username and password
        this.doAuthenticate(request.getUsername(), request.getPassword());

        // Load user details
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());

        // Generate token
        String token = jwtHelper.generateToken(userDetails);

        // Create and return response
        JWTResponse response = new JWTResponse(token, userDetails.getUsername());
        return response;
    }

    private void doAuthenticate(String username, String password) {
        UsernamePasswordAuthenticationToken authentication = 
            new UsernamePasswordAuthenticationToken(username, password);
        
        try {
            authenticationManager.authenticate(authentication);
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Invalid Username or Password");
        }
    }
}

