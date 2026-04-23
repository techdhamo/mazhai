package org.mazhai.controller;

import jakarta.validation.Valid;
import org.mazhai.dto.AuthRequest;
import org.mazhai.dto.AuthResponse;
import org.mazhai.dto.UserResponse;
import org.mazhai.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
    
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }
    
    @PostMapping("/exchange")
    public ResponseEntity<AuthResponse> exchangeFirebaseToken(@RequestBody String firebaseToken) {
        return ResponseEntity.ok(authService.exchangeFirebaseToken(firebaseToken));
    }
    
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@RequestHeader("Authorization") String token) {
        String jwt = token.replace("Bearer ", "");
        return ResponseEntity.ok(authService.getCurrentUser(jwt));
    }
    
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.ok().build();
    }
}
