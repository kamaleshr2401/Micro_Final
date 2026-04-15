package com.urbanissue.tracker.service;
 
public interface EmailService {

    void sendCredentials(String toEmail, String name, String password);

    void sendStatusUpdate(String toEmail, String citizenName, Long issueId, String newStatus, String category);

    void sendAssignmentNotification(String toEmail, String engineerName, Long issueId, String category, String address);

    void sendEscalationAlert(String toEmail, String officerName, Long issueId, String reason);

    void sendSendBackNotification(String toEmail, String engineerName, Long issueId, String comment);

}
 