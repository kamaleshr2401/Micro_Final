package com.urbanissue.tracker.dto.response;
 
import java.time.LocalDateTime;

import java.util.List;
 
public class IssueResponse {
 
    private Long id;

    private String title, description, categoryName, status;

    private Double latitude, longitude;

    private String address, wardName, citizenName, engineerName;

    private List<String> photoUrls;           // all photos (backward compat)

    private List<String> reportPhotoUrls;     // ✅ NEW — citizen report photos

    private List<String> resolutionPhotoUrls; // ✅ NEW — engineer resolution photos

    private LocalDateTime createdAt, closedAt;
 
    public IssueResponse() {}
 
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }
 
    public String getTitle() { return title; }

    public void setTitle(String t) { this.title = t; }
 
    public String getDescription() { return description; }

    public void setDescription(String d) { this.description = d; }
 
    public String getCategoryName() { return categoryName; }

    public void setCategoryName(String c) { this.categoryName = c; }
 
    public String getStatus() { return status; }

    public void setStatus(String s) { this.status = s; }
 
    public Double getLatitude() { return latitude; }

    public void setLatitude(Double lat) { this.latitude = lat; }
 
    public Double getLongitude() { return longitude; }

    public void setLongitude(Double lon) { this.longitude = lon; }
 
    public String getAddress() { return address; }

    public void setAddress(String a) { this.address = a; }
 
    public String getWardName() { return wardName; }

    public void setWardName(String w) { this.wardName = w; }
 
    public String getCitizenName() { return citizenName; }

    public void setCitizenName(String c) { this.citizenName = c; }
 
    public String getEngineerName() { return engineerName; }

    public void setEngineerName(String e) { this.engineerName = e; }
 
    public List<String> getPhotoUrls() { return photoUrls; }

    public void setPhotoUrls(List<String> p) { this.photoUrls = p; }
 
    // ✅ NEW getters/setters

    public List<String> getReportPhotoUrls() { return reportPhotoUrls; }

    public void setReportPhotoUrls(List<String> p) { this.reportPhotoUrls = p; }
 
    public List<String> getResolutionPhotoUrls() { return resolutionPhotoUrls; }

    public void setResolutionPhotoUrls(List<String> p) { this.resolutionPhotoUrls = p; }
 
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setCreatedAt(LocalDateTime t) { this.createdAt = t; }
 
    public LocalDateTime getClosedAt() { return closedAt; }

    public void setClosedAt(LocalDateTime t) { this.closedAt = t; }

}
 