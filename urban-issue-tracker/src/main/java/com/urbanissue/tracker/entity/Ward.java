package com.urbanissue.tracker.entity;
 
import jakarta.persistence.*;

import java.time.LocalDateTime;
 
@Entity

@Table(name = "wards")

public class Ward {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
 
    @Column(nullable = false, unique = true)

    private String name;
 
    private String district;

    private String state;
 
    @Column(name = "created_at")

    private LocalDateTime createdAt;
 
    @PrePersist

    public void prePersist() { this.createdAt = LocalDateTime.now(); }
 
    public Ward() {}
 
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getDistrict() { return district; }

    public void setDistrict(String district) { this.district = district; }

    public String getState() { return state; }

    public void setState(String state) { this.state = state; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

}
 