// entity/Issue.java

package com.urbanissue.tracker.entity;
 
import com.urbanissue.tracker.enums.IssueStatus;

import jakarta.persistence.*;

import java.time.LocalDateTime;

import java.util.ArrayList;

import java.util.List;
 
@Entity

@Table(name = "issues")

public class Issue {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
 
    @Column(nullable = false)

    private String title;
 
    @Column(nullable = false, columnDefinition = "TEXT")

    private String description;
 
    @ManyToOne(fetch = FetchType.EAGER)

    @JoinColumn(name = "category_id", nullable = false)

    private Category category;
 
    @Enumerated(EnumType.STRING)

    @Column(nullable = false)

    private IssueStatus status = IssueStatus.REPORTED;
 
    private Double latitude;

    private Double longitude;

    private String address;
 
    @ManyToOne(fetch = FetchType.EAGER)

    @JoinColumn(name = "ward_id")

    private Ward ward;
 
    @ManyToOne(fetch = FetchType.EAGER)

    @JoinColumn(name = "citizen_id", nullable = false)

    private User citizen;
 
    @ManyToOne(fetch = FetchType.EAGER)

    @JoinColumn(name = "engineer_id")

    private User engineer;
 
    @OneToMany(mappedBy = "issue", cascade = CascadeType.ALL, orphanRemoval = true)

    private List<IssuePhoto> photos = new ArrayList<>();
 
    @Column(name = "created_at")

    private LocalDateTime createdAt;
 
    @Column(name = "updated_at")

    private LocalDateTime updatedAt;
 
    @Column(name = "closed_at")

    private LocalDateTime closedAt;
 
    @PrePersist

    public void prePersist() {

        this.createdAt = LocalDateTime.now();

        this.updatedAt = LocalDateTime.now();

    }
 
    @PreUpdate

    public void preUpdate() { this.updatedAt = LocalDateTime.now(); }
 
    public Issue() {}
 
    public static Builder builder() { return new Builder(); }

    public static class Builder {

        private String title, description, address;

        private Category category;

        private IssueStatus status = IssueStatus.REPORTED;

        private Double latitude, longitude;

        private Ward ward;

        private User citizen, engineer;
 
        public Builder title(String t) { this.title = t; return this; }

        public Builder description(String d) { this.description = d; return this; }

        public Builder address(String a) { this.address = a; return this; }

        public Builder category(Category c) { this.category = c; return this; }

        public Builder status(IssueStatus s) { this.status = s; return this; }

        public Builder latitude(Double lat) { this.latitude = lat; return this; }

        public Builder longitude(Double lon) { this.longitude = lon; return this; }

        public Builder ward(Ward w) { this.ward = w; return this; }

        public Builder citizen(User c) { this.citizen = c; return this; }

        public Builder engineer(User e) { this.engineer = e; return this; }

        public Issue build() {

            Issue i = new Issue();

            i.title = title; i.description = description; i.address = address;

            i.category = category; i.status = status; i.latitude = latitude;

            i.longitude = longitude; i.ward = ward; i.citizen = citizen;

            i.engineer = engineer;

            return i;

        }

    }
 
    // Getters & Setters

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }

    public void setTitle(String t) { this.title = t; }

    public String getDescription() { return description; }

    public void setDescription(String d) { this.description = d; }

    public Category getCategory() { return category; }

    public void setCategory(Category c) { this.category = c; }

    public IssueStatus getStatus() { return status; }

    public void setStatus(IssueStatus s) { this.status = s; }

    public Double getLatitude() { return latitude; }

    public void setLatitude(Double lat) { this.latitude = lat; }

    public Double getLongitude() { return longitude; }

    public void setLongitude(Double lon) { this.longitude = lon; }

    public String getAddress() { return address; }

    public void setAddress(String a) { this.address = a; }

    public Ward getWard() { return ward; }

    public void setWard(Ward w) { this.ward = w; }

    public User getCitizen() { return citizen; }

    public void setCitizen(User c) { this.citizen = c; }

    public User getEngineer() { return engineer; }

    public void setEngineer(User e) { this.engineer = e; }

    public List<IssuePhoto> getPhotos() { return photos; }

    public void setPhotos(List<IssuePhoto> p) { this.photos = p; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public LocalDateTime getClosedAt() { return closedAt; }

    public void setClosedAt(LocalDateTime t) { this.closedAt = t; }

}
 