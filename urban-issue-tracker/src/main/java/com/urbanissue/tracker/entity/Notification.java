// entity/Notification.java

package com.urbanissue.tracker.entity;
 
import jakarta.persistence.*;

import java.time.LocalDateTime;
 
@Entity

@Table(name = "notifications")

public class Notification {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
 
    @ManyToOne(fetch = FetchType.EAGER)

    @JoinColumn(name = "user_id", nullable = false)

    private User user;
 
    @Column(nullable = false)

    private String message;
 
    @Column(name = "is_read")

    private Boolean isRead = false;
 
    @Column(name = "issue_id")

    private Long issueId;
 
    @Column(name = "created_at")

    private LocalDateTime createdAt;
 
    @PrePersist

    public void prePersist() { this.createdAt = LocalDateTime.now(); }
 
    public Notification() {}
 
    public static Builder builder() { return new Builder(); }

    public static class Builder {

        private User user; private String message;

        private Boolean isRead = false; private Long issueId;

        public Builder user(User u) { this.user = u; return this; }

        public Builder message(String m) { this.message = m; return this; }

        public Builder isRead(Boolean r) { this.isRead = r; return this; }

        public Builder issueId(Long id) { this.issueId = id; return this; }

        public Notification build() {

            Notification n = new Notification();

            n.user = user; n.message = message;

            n.isRead = isRead; n.issueId = issueId;

            return n;

        }

    }
 
    public Long getId() { return id; }

    public User getUser() { return user; }

    public void setUser(User u) { this.user = u; }

    public String getMessage() { return message; }

    public void setMessage(String m) { this.message = m; }

    public Boolean getIsRead() { return isRead; }

    public void setIsRead(Boolean r) { this.isRead = r; }

    public Long getIssueId() { return issueId; }

    public void setIssueId(Long id) { this.issueId = id; }

    public LocalDateTime getCreatedAt() { return createdAt; }

}
 