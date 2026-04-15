// dto/response/UserResponse.java

package com.urbanissue.tracker.dto.response;
 
public class UserResponse {

    private Long id;

    private String name, email, role, status, wardName, phone, address;
 
    public UserResponse() {}

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }

    public String getName() { return name; } public void setName(String n) { this.name = n; }

    public String getEmail() { return email; } public void setEmail(String e) { this.email = e; }

    public String getRole() { return role; } public void setRole(String r) { this.role = r; }

    public String getStatus() { return status; } public void setStatus(String s) { this.status = s; }

    public String getWardName() { return wardName; } public void setWardName(String w) { this.wardName = w; }

    public String getPhone() { return phone; } public void setPhone(String p) { this.phone = p; }

    public String getAddress() { return address; } public void setAddress(String a) { this. address = a; }

}
 