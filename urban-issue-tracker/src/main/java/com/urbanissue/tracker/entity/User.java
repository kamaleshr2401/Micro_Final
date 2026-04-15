// entity/User.java

package com.urbanissue.tracker.entity;
 
import com.urbanissue.tracker.enums.Role;

import com.urbanissue.tracker.enums.UserStatus;

import jakarta.persistence.*;

import java.time.LocalDateTime;
 
@Entity

@Table(name = "users")

public class User {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
 
    @Column(nullable = false)

    private String name;
 
    @Column(nullable = false, unique = true)

    private String email;
 
    @Column(nullable = false)

    private String password;
 
    private String phone;

    private String address;
 
    @Enumerated(EnumType.STRING)

    @Column(nullable = false)

    private Role role;
 
    @Enumerated(EnumType.STRING)

    @Column(nullable = false)

    private UserStatus status = UserStatus.ACTIVE;
 
    @ManyToOne(fetch = FetchType.EAGER)

    @JoinColumn(name = "ward_id")

    private Ward ward;
 
    @Column(name = "email_verified")

    private Boolean emailVerified = false;
 
    @Column(name = "must_change_password")

    private Boolean mustChangePassword = false;
 
    @Column(name = "created_at")

    private LocalDateTime createdAt;
 
    @Column(name = "updated_at")

    private LocalDateTime updatedAt;
 
    @PrePersist

    public void prePersist() {

        this.createdAt = LocalDateTime.now();

        this.updatedAt = LocalDateTime.now();

    }
 
    @PreUpdate

    public void preUpdate() { this.updatedAt = LocalDateTime.now(); }
 
    // No-arg constructor

    public User() {}
 
    // All-arg constructor

    public User(Long id, String name, String email, String password, String phone,

                String address, Role role, UserStatus status, Ward ward,

                Boolean emailVerified, Boolean mustChangePassword,

                LocalDateTime createdAt, LocalDateTime updatedAt) {

        this.id = id; this.name = name; this.email = email;

        this.password = password; this.phone = phone; this.address = address;

        this.role = role; this.status = status; this.ward = ward;

        this.emailVerified = emailVerified; this.mustChangePassword = mustChangePassword;

        this.createdAt = createdAt; this.updatedAt = updatedAt;

    }
 
    // Builder

    public static Builder builder() { return new Builder(); }

    public static class Builder {

        private Long id; private String name; private String email;

        private String password; private String phone; private String address;

        private Role role; private UserStatus status = UserStatus.ACTIVE;

        private Ward ward; private Boolean emailVerified = false;

        private Boolean mustChangePassword = false;
 
        public Builder id(Long id) { this.id = id; return this; }

        public Builder name(String name) { this.name = name; return this; }

        public Builder email(String email) { this.email = email; return this; }

        public Builder password(String password) { this.password = password; return this; }

        public Builder phone(String phone) { this.phone = phone; return this; }

        public Builder address(String address) { this.address = address; return this; }

        public Builder role(Role role) { this.role = role; return this; }

        public Builder status(UserStatus status) { this.status = status; return this; }

        public Builder ward(Ward ward) { this.ward = ward; return this; }

        public Builder emailVerified(Boolean v) { this.emailVerified = v; return this; }

        public Builder mustChangePassword(Boolean v) { this.mustChangePassword = v; return this; }

        public User build() {

            User u = new User();

            u.id = id; u.name = name; u.email = email; u.password = password;

            u.phone = phone; u.address = address; u.role = role; u.status = status;

            u.ward = ward; u.emailVerified = emailVerified;

            u.mustChangePassword = mustChangePassword;

            return u;

        }

    }
 
    // Getters & Setters

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }

    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }

    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }

    public void setAddress(String address) { this.address = address; }

    public Role getRole() { return role; }

    public void setRole(Role role) { this.role = role; }

    public UserStatus getStatus() { return status; }

    public void setStatus(UserStatus status) { this.status = status; }

    public Ward getWard() { return ward; }

    public void setWard(Ward ward) { this.ward = ward; }

    public Boolean getEmailVerified() { return emailVerified; }

    public void setEmailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; }

    public Boolean getMustChangePassword() { return mustChangePassword; }

    public void setMustChangePassword(Boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }

}
 