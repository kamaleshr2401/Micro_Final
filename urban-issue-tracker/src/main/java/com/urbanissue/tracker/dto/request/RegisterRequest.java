package com.urbanissue.tracker.dto.request;
 
import jakarta.validation.constraints.*;
 
public class RegisterRequest {
 
    @NotBlank @Size(min=2, max=100) private String name;

    @NotBlank @Email                private String email;

    @NotBlank @Size(min=8)          private String password;

    private String phone;

    private String address;

    private Long wardId;   
 
    public String getName()     { return name; }     public void setName(String n)     { this.name = n; }

    public String getEmail()    { return email; }    public void setEmail(String e)    { this.email = e; }

    public String getPassword() { return password; } public void setPassword(String p) { this.password = p; }

    public String getPhone()    { return phone; }    public void setPhone(String p)    { this.phone = p; }

    public String getAddress()  { return address; }  public void setAddress(String a)  { this.address = a; }
 
    // ✅ ADD

    public Long getWardId() { return wardId; }

    public void setWardId(Long wardId) { this.wardId = wardId; }

}
 