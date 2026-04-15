// dto/request/AssignIssueRequest.java

package com.urbanissue.tracker.dto.request;

import jakarta.validation.constraints.*;
 
public class AssignIssueRequest {

    @NotNull private Long engineerId;

    public Long getEngineerId() { return engineerId; }

    public void setEngineerId(Long e) { this.engineerId = e; }

}
 