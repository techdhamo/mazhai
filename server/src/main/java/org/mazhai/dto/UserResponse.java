package org.mazhai.dto;

import java.util.UUID;

public class UserResponse {
    private UUID id;
    private String email;
    private String phone;
    private String name;
    private String tier;
    private Integer aiQueriesRemaining;
    
    public UserResponse() {}
    
    public UserResponse(UUID id, String email, String phone, String name, String tier, Integer aiQueriesRemaining) {
        this.id = id;
        this.email = email;
        this.phone = phone;
        this.name = name;
        this.tier = tier;
        this.aiQueriesRemaining = aiQueriesRemaining;
    }
    
    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }
    
    public Integer getAiQueriesRemaining() { return aiQueriesRemaining; }
    public void setAiQueriesRemaining(Integer aiQueriesRemaining) { this.aiQueriesRemaining = aiQueriesRemaining; }
}
