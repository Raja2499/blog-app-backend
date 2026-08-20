package com.blogapp.config;

import com.blogapp.exception.CustomException;
import com.blogapp.repository.UserRepository;
import com.blogapp.service.BaseService;
import com.blogapp.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtTokenProvider jwtService; // Use this as your single source of truth

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private CrudOperationHelper crudHelper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BaseService baseService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        logger.info("Processing request: " + request.getRequestURI());
        final String authHeader = request.getHeader("Authorization");

        // 1. Validate Header
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            logger.error("Missing or invalid token");
            return;
        }

        // 2. Extract Token
        final String jwt = authHeader.substring(7);

        try {
            final String username = jwtService.extractUsername(jwt);
            logger.info("Attempting to authenticate user: {}", username);

            try{
                baseService.setAuthenticatedUser(crudHelper.findByUsername(userRepository, username)
                        .orElseThrow(() -> new CustomException("ER001", HttpStatus.NOT_FOUND, "User")));
            }catch (Exception e) {
                logger.error("Failed to set authenticated user", e);
            }

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

                // 3. Validate Token and Authenticate
                if (jwtService.isTokenValid(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    logger.info("Successfully set security context for user: {}", username);
                }
            }
        } catch (Exception e) {
            logger.error("Security Authentication Failed: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}