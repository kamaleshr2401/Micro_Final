// dto/request/UpdateStatusRequest.java

package com.urbanissue.tracker.dto.request;

import com.urbanissue.tracker.enums.IssueStatus;

import jakarta.validation.constraints.*;
 
public class UpdateStatusRequest {

    @NotNull private IssueStatus status;

    private String remarks;

    public IssueStatus getStatus() { return status; } public void setStatus(IssueStatus s) { this.status = s; }

    public String getRemarks() { return remarks; } public void setRemarks(String r) { this.remarks = r; }

}
 