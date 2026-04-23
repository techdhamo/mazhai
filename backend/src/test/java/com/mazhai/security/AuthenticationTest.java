package com.mazhai.security;

import com.mazhai.security.dto.LoginRequest;
import com.mazhai.security.dto.RegistrationRequest;
import com.mazhai.security.service.JwtTokenService;
import com.mazhai.security.service.SecureLoginService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test authentication flow
 */
@SpringBootTest
@ActiveProfiles("test")
public class AuthenticationTest {

    @Autowired
    private JwtTokenService jwtTokenService;

    @Test
    public void testJwtTokenGeneration() {
        // Test JWT token generation without database
        String token = jwtTokenService.generateTestToken("test@example.com", "FREE");
        
        assertNotNull(token);
        assertTrue(token.startsWith("eyJ"));
        
        // Test token validation
        boolean isValid = jwtTokenService.validateToken(token);
        assertTrue(isValid);
        
        // Test claim extraction
        String email = jwtTokenService.extractEmail(token);
        assertEquals("test@example.com", email);
    }

    @Test
    public void testLoginRequestValidation() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");
        
        assertNotNull(request);
        assertEquals("test@example.com", request.getEmail());
        assertEquals("password123", request.getPassword());
    }

    @Test
    public void testRegistrationRequestValidation() {
        RegistrationRequest request = new RegistrationRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");
        request.setFirstName("John");
        request.setLastName("Doe");
        
        assertNotNull(request);
        assertEquals("test@example.com", request.getEmail());
        assertEquals("password123", request.getPassword());
        assertEquals("John", request.getFirstName());
        assertEquals("Doe", request.getLastName());
    }
}
