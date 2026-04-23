package org.mazhai.service;

import org.mazhai.dto.AuthRequest;
import org.mazhai.dto.AuthResponse;
import org.mazhai.dto.UserResponse;
import org.mazhai.model.AiQuota;
import org.mazhai.model.User;
import org.mazhai.repository.AiQuotaRepository;
import org.mazhai.repository.UserRepository;
import org.mazhai.security.JwtUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {
    
    private final UserRepository userRepository;
    private final AiQuotaRepository aiQuotaRepository;
    private final JwtUtil jwtUtil;
    
    public AuthService(UserRepository userRepository, AiQuotaRepository aiQuotaRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.aiQuotaRepository = aiQuotaRepository;
        this.jwtUtil = jwtUtil;
    }
    
    @Transactional
    public AuthResponse register(AuthRequest request) {
        // Check if user already exists
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Phone already registered");
        }
        
        // Create new user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setName(request.getName());
        user.setTier(User.UserTier.FREE);
        user.setFirebaseUid(request.getFirebaseUid());
        user.setGoogleId(request.getGoogleId());
        user.setGithubId(request.getGithubId());
        
        user = userRepository.save(user);
        
        // Create AI quota
        AiQuota quota = new AiQuota();
        quota.setUserId(user.getId());
        quota.setUser(user);
        quota.setQueriesRemaining(5);
        quota.setResetAt(LocalDateTime.now().plusHours(24));
        
        aiQuotaRepository.save(quota);
        
        // Generate JWT
        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getTier().name());
        
        return new AuthResponse(token, mapToUserResponse(user, quota));
    }
    
    @Transactional
    public AuthResponse login(AuthRequest request) {
        final User user;
        
        if (request.getEmail() != null) {
            user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else if (request.getPhone() != null) {
            user = userRepository.findByPhone(request.getPhone())
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else {
            throw new RuntimeException("Invalid credentials");
        }
        
        // Get or create AI quota
        AiQuota quota = aiQuotaRepository.findById(user.getId())
                .orElseGet(() -> {
                    AiQuota newQuota = new AiQuota();
                    newQuota.setUserId(user.getId());
                    newQuota.setUser(user);
                    newQuota.setQueriesRemaining(5);
                    newQuota.setResetAt(LocalDateTime.now().plusHours(24));
                    return aiQuotaRepository.save(newQuota);
                });
        
        // Reset quota if expired
        if (LocalDateTime.now().isAfter(quota.getResetAt())) {
            quota.setQueriesRemaining(user.getTier() == User.UserTier.PRO ? 999999 : 5);
            quota.setResetAt(LocalDateTime.now().plusHours(24));
            aiQuotaRepository.save(quota);
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getTier().name());
        
        return new AuthResponse(token, mapToUserResponse(user, quota));
    }
    
    @Transactional
    public AuthResponse exchangeFirebaseToken(String firebaseToken) {
        // In production, verify the Firebase token with Firebase Admin SDK
        // For now, we'll create a mock implementation
        
        // Extract user info from Firebase token (mock)
        String email = "user@example.com"; // Extract from Firebase token
        String name = "User"; // Extract from Firebase token
        String firebaseUid = "firebase-uid"; // Extract from Firebase token
        
        User user = userRepository.findByFirebaseUid(firebaseUid)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setName(name);
                    newUser.setTier(User.UserTier.FREE);
                    newUser.setFirebaseUid(firebaseUid);
                    return userRepository.save(newUser);
                });
        
        AiQuota quota = aiQuotaRepository.findById(user.getId())
                .orElseGet(() -> {
                    AiQuota newQuota = new AiQuota();
                    newQuota.setUserId(user.getId());
                    newQuota.setUser(user);
                    newQuota.setQueriesRemaining(5);
                    newQuota.setResetAt(LocalDateTime.now().plusHours(24));
                    return aiQuotaRepository.save(newQuota);
                });
        
        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getTier().name());
        
        return new AuthResponse(token, mapToUserResponse(user, quota));
    }
    
    public UserResponse getCurrentUser(String token) {
        UUID userId = jwtUtil.extractUserId(token);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        AiQuota quota = aiQuotaRepository.findById(userId)
                .orElse(null);
        
        return mapToUserResponse(user, quota);
    }
    
    private UserResponse mapToUserResponse(User user, AiQuota quota) {
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getPhone(),
            user.getName(),
            user.getTier().name(),
            quota != null ? quota.getQueriesRemaining() : 0
        );
    }
}
