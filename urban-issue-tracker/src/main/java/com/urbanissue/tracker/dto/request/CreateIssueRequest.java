// dto/request/CreateIssueRequest.java

package com.urbanissue.tracker.dto.request;

import jakarta.validation.constraints.*;
 
public class CreateIssueRequest {

    @NotBlank @Size(min=5, max=200) private String title;

    @NotBlank @Size(min=20) private String description;

    @NotNull private Long categoryId;

    @NotNull private Double latitude;

    @NotNull private Double longitude;

    private String address;

    public String getTitle() { return title; } public void setTitle(String t) { this.title = t; }

    public String getDescription() { return description; } public void setDescription(String d) { this.description = d; }

    public Long getCategoryId() { return categoryId; } public void setCategoryId(Long c) { this.categoryId = c; }

    public Double getLatitude() { return latitude; } public void setLatitude(Double lat) { this.latitude = lat; }

    public Double getLongitude() { return longitude; } public void setLongitude(Double lon) { this.longitude = lon; }

    public String getAddress() { return address; } public void setAddress(String a) { this. address = a; }

}
 