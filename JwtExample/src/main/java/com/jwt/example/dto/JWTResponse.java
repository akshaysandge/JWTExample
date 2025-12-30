package com.jwt.example.dto;

public class JWTResponse {
    
    private String token;
    private String username;

    public JWTResponse() {
    }

    public JWTResponse(String token, String username) {
        this.token = token;
        this.username = username;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}

