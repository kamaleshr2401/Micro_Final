// dto/request/EscalateRequest.java

package com.urbanissue.tracker.dto.request;

import jakarta.validation.constraints.*;
 
public class EscalateRequest {

    @NotBlank @Size(min=20) private String reason;

    public String getReason() { return reason; }

    public void setReason(String r) { this. reason = r; }

}
 