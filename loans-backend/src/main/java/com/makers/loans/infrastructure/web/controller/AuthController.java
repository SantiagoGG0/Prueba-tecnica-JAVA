package com.makers.loans.infrastructure.web.controller;

import com.makers.loans.infrastructure.security.JwtUtil;
import com.makers.loans.infrastructure.web.dto.LoginRequest;
import com.makers.loans.infrastructure.web.dto.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authManager, JwtUtil jwtUtil) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        var auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        var userDetails = (UserDetails) auth.getPrincipal();
        String role = userDetails.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");
        String token = jwtUtil.generate(userDetails.getUsername(), role);
        return ResponseEntity.ok(new LoginResponse(token, userDetails.getUsername(), role));
    }
}
