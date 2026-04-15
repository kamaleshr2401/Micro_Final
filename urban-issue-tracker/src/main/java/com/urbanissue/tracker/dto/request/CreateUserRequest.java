package com.urbanissue.tracker.dto.request;
 
import jakarta.validation.constraints.*;
 
public class CreateUserRequest {
 
    @NotBlank @Size(min = 2, max = 100)

    private String name;
 
    @NotBlank @Email

    private String email;
 
    private String phone;
 
    private String address;
 
    private Long wardId;
 
    public String getName()    { return name; }

    public String getEmail()   { return email; }

    public String getPhone()   { return phone; }

    public String getAddress() { return address; }

    public Long   getWardId()  { return wardId; }
 
    public void setName(String name)       { this.name = name; }

    public void setEmail(String email)     { this.email = email; }

    public void setPhone(String phone)     { this.phone = phone; }

    public void setAddress(String address) { this.address = address; }

    public void setWardId(Long wardId)     { this.wardId = wardId; }

}
 