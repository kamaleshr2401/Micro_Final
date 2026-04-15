package com.urbanissue.tracker.entity;
 
import jakarta.persistence.*;
 
@Entity

@Table(name = "categories")

public class Category {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
 
    @Column(nullable = false, unique = true)

    private String name;
 
    private String description;
 
    private String department;           
 
    private Integer defaultSlaHours;    
 
    public Category() {}
 
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }
 
    public String getName() { return name; }

    public void setName(String name) { this.name = name; }
 
    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }
 
    // ✅ ADD

    public String getDepartment() { return department; }

    public void setDepartment(String department) { this.department = department; }
 
    // ✅ ADD

    public Integer getDefaultSlaHours() { return defaultSlaHours; }

    public void setDefaultSlaHours(Integer defaultSlaHours) { this.defaultSlaHours = defaultSlaHours; }

}
 