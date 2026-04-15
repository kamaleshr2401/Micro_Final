// dto/request/ChangePasswordRequest.java

package com.urbanissue.tracker.dto.request;

import jakarta.validation.constraints.*;
 
public class ChangePasswordRequest {

    @NotBlank private String currentPassword;

    @NotBlank @Size(min=8) private String newPassword;

    public String getCurrentPassword() { return currentPassword; } public void setCurrentPassword(String c) { this.currentPassword = c; }

    public String getNewPassword() { return newPassword; } public void setNewPassword(String n) { this.newPassword = n; }

}
 