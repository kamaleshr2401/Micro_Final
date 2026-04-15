package com.urbanissue.tracker.entity;
 
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

import java.time.LocalDateTime;
 
@Entity

@Table(name = "issue_status_history")

public class IssueStatusHistory {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
 
    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "issue_id", nullable = false)

    @JsonIgnore                         

    private Issue issue;
 
    @Column(name = "previous_status")

    private String previousStatus;
 
    @Column(name = "new_status", nullable = false)

    private String newStatus;
 
    @ManyToOne(fetch = FetchType.EAGER)  // ✅ changed LAZY → EAGER so name loads

    @JoinColumn(name = "changed_by")

    private User changedBy;
 
    private String remarks;
 
    @Column(name = "changed_at")

    private LocalDateTime changedAt;
 
    @PrePersist

    public void prePersist() { this.changedAt = LocalDateTime.now(); }
 
    public IssueStatusHistory() {}
 
    // ✅ Virtual getter — frontend uses h.changedByName

    public String getChangedByName() {

        return changedBy != null ? changedBy.getName() : "System";

    }
 
    public static Builder builder() { return new Builder(); }

    public static class Builder {

        private Issue issue;

        private String previousStatus, newStatus, remarks;

        private User changedBy;
 
        public Builder issue(Issue i)           { this.issue = i; return this; }

        public Builder previousStatus(String s) { this.previousStatus = s; return this; }

        public Builder newStatus(String s)      { this.newStatus = s; return this; }

        public Builder changedBy(User u)        { this.changedBy = u; return this; }

        public Builder remarks(String r)        { this.remarks = r; return this; }
 
        public IssueStatusHistory build() {

            IssueStatusHistory h = new IssueStatusHistory();

            h.issue          = issue;

            h.previousStatus = previousStatus;

            h.newStatus      = newStatus;

            h.changedBy      = changedBy;

            h.remarks        = remarks;

            return h;

        }

    }
 
    public Long getId()                     { return id; }

    public Issue getIssue()                 { return issue; }

    public void setIssue(Issue i)           { this.issue = i; }

    public String getPreviousStatus()       { return previousStatus; }

    public void setPreviousStatus(String s) { this.previousStatus = s; }

    public String getNewStatus()            { return newStatus; }

    public void setNewStatus(String s)      { this.newStatus = s; }

    public User getChangedBy()              { return changedBy; }

    public void setChangedBy(User u)        { this.changedBy = u; }

    public String getRemarks()              { return remarks; }

    public void setRemarks(String r)        { this.remarks = r; }

    public LocalDateTime getChangedAt()     { return changedAt; }

}
 