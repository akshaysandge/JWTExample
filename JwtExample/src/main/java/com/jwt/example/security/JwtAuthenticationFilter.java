package com.jwt.example.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtHelper jwtHelper;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Try to get Authorization header (case-insensitive)
        String requestTokenHeader = request.getHeader("Authorization");
        if (requestTokenHeader == null) {
            requestTokenHeader = request.getHeader("authorization");
        }

        String username = null;
        String jwtToken = null;

        // JWT Token is in the form "Bearer token". Remove Bearer word and get only the Token
        if (requestTokenHeader != null && !requestTokenHeader.trim().isEmpty()) {
            String trimmedHeader = requestTokenHeader.trim();
            
            // Case-insensitive check for "Bearer " prefix
            if (trimmedHeader.length() > 7 && trimmedHeader.substring(0, 7).equalsIgnoreCase("Bearer ")) {
                // Extract token starting after "Bearer " (7 characters)
                jwtToken = trimmedHeader.substring(7).trim();
                
                // Validate token is not empty and has correct format
                if (jwtToken.isEmpty()) {
                    logger.warn("JWT Token is empty after Bearer prefix");
                } else {
                    try {
                        // Validate token format (JWT should have 3 parts separated by dots)
                        String[] parts = jwtToken.split("\\.");
                        if (parts.length == 3) {
                            username = jwtHelper.getUsernameFromToken(jwtToken);
                            logger.debug("Successfully extracted username from JWT token: " + username);
                        } else {
                            logger.warn("Invalid JWT token format. Token should have 3 parts separated by dots. Found: " + parts.length + " parts. Token preview: " + jwtToken.substring(0, Math.min(20, jwtToken.length())));
                        }
                    } catch (Exception e) {
                        logger.error("Unable to get JWT Token: " + e.getMessage(), e);
                    }
                }
            } else {
                logger.warn("JWT Token does not begin with Bearer String. Header value (first 50 chars): " + 
                    trimmedHeader.substring(0, Math.min(50, trimmedHeader.length())));
            }
        }

        // Once we get the token validate it and set authentication
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
                logger.debug("User found: " + username);

                // If token is valid, configure Spring Security to manually set authentication
                if (jwtHelper.validateToken(jwtToken, userDetails)) {
                    logger.debug("Token validated successfully for user: " + username);
                    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = 
                        new UsernamePasswordAuthenticationToken(
                            userDetails, 
                            null, 
                            userDetails.getAuthorities()
                        );
                    usernamePasswordAuthenticationToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    
                    // After setting the Authentication in the context, we specify
                    // that the current user is authenticated. So it passes the
                    // Spring Security Configurations successfully.
                    SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                    logger.debug("Authentication set in SecurityContext for user: " + username);
                } else {
                    logger.warn("Token validation failed for user: " + username);
                }
            } catch (org.springframework.security.core.userdetails.UsernameNotFoundException e) {
                logger.error("User not found: " + username, e);
            } catch (Exception e) {
                logger.error("Error during authentication for user: " + username, e);
            }
        } else if (username == null && jwtToken != null) {
            logger.warn("Username is null but token exists. Token parsing may have failed.");
        }

        filterChain.doFilter(request, response);
    }
}

