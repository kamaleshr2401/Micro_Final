// entity/IssuePhoto.java

package com.urbanissue.tracker.entity;
 
import com.urbanissue.tracker.enums.PhotoType;

import jakarta.persistence.*;

import java.time.LocalDateTime;
 
@Entity

@Table(name = "issue_photos")

public class IssuePhoto {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
 
    @ManyToOne(fetch = FetchType.EAGER)

    @JoinColumn(name = "issue_id", nullable = false)

    private Issue issue;
 
    @Column(name = "photo_url", nullable = false)

    private String photoUrl;
 
    @Enumerated(EnumType.STRING)

    @Column(name = "photo_type")

    private PhotoType photoType;
 
    @Column(name = "uploaded_at")

    private LocalDateTime uploadedAt;
 
    @PrePersist

    public void prePersist() { this.uploadedAt = LocalDateTime.now(); }
 
    public IssuePhoto() {}
 
    public static Builder builder() { return new Builder(); }

    public static class Builder {

        private Issue issue;

        private String photoUrl;

        private PhotoType photoType;

        public Builder issue(Issue i) { this.issue = i; return this; }

        public Builder photoUrl(String u) { this.photoUrl = u; return this; }

        public Builder photoType(PhotoType t) { this.photoType = t; return this; }

        public IssuePhoto build() {

            IssuePhoto p = new IssuePhoto();

            p.issue = issue; p.photoUrl = photoUrl; p.photoType = photoType;

            return p;

        }

    }
 
    public Long getId() { return id; }

    public Issue getIssue() { return issue; }

    public void setIssue(Issue issue) { this.issue = issue; }

    public String getPhotoUrl() { return photoUrl; }

    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public PhotoType getPhotoType() { return photoType; }

    public void setPhotoType(PhotoType photoType) { this.photoType = photoType; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }

}
 