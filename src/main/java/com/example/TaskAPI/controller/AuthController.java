package com.example.TaskAPI.controller;

import com.example.TaskAPI.model.LoginRequest;
import com.example.TaskAPI.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AuthController {

    private final AuthenticationManager authManager;

    private final JwtService jwtService;

    public AuthController(AuthenticationManager authManager, JwtService jwtService) {
        this.authManager = authManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {

        try {
            // Inloggning valideras först så att token bara skapas för verifierad användare.
            authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));

            // Token används för stateless autentisering i efterföljande API-anrop.
            String token = jwtService.generateToken(req.getUsername());

            // Endast token returneras för att hålla svaret minimalt och undvika läckage av intern info.
            return ResponseEntity.ok(Map.of("token", token));
        } catch ( Exception e) {
            // Samma felkod för alla misslyckade inloggningar minskar informationsläckage.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

}
