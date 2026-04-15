// dto/response/AuthResponse.java

package com.urbanissue.tracker.dto.response;
 
public class AuthResponse {

    private String token;

    private String tokenType = "Bearer";

    private Long userId;

    private String name;

    private String email;

    private String role;

    private boolean mustChangePassword;
 
    public AuthResponse() {}

    public AuthResponse(String token, Long userId, String name, String email, String role, boolean mustChangePassword) {

        this.token = token; this.userId = userId; this.name = name;

        this.email = email; this.role = role; this.mustChangePassword = mustChangePassword;

    }

    public String getToken() { return token; } public void setToken(String t) { this.token = t; }

    public String getTokenType() { return tokenType; }

    public Long getUserId() { return userId; } public void setUserId(Long id) { this.userId = id; }

    public String getName() { return name; } public void setName(String n) { this.name = n; }

    public String getEmail() { return email; } public void setEmail(String e) { this.email = e; }

    public String getRole() { return role; } public void setRole(String r) { this.role = r; }

    public boolean isMustChangePassword() { return mustChangePassword; }

    public void setMustChangePassword(boolean m) { this.mustChangePassword = m; }

}
 