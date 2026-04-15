package com.urbanissue.tracker.service.impl;
 
import com.urbanissue.tracker.service.EmailService;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.mail.SimpleMailMessage;

import org.springframework.mail.javamail.JavaMailSender;

import org.springframework.scheduling.annotation.Async;

import org.springframework.stereotype.Service;
 
@Service

public class EmailServiceImpl implements EmailService {
 
    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
 
    private final JavaMailSender mailSender;
 
    @Value("${app.mail.from}")

    private String from;
 
    public EmailServiceImpl(JavaMailSender mailSender) {

        this.mailSender = mailSender;

    }
 
    private void send(String to, String subject, String body) {

        try {

            SimpleMailMessage msg = new SimpleMailMessage();

            msg.setFrom(from);

            msg.setTo(to);

            msg.setSubject(subject);

            msg.setText(body);

            mailSender.send(msg);

            log.info("Email sent to {}", to);

        } catch (Exception e) {

            log.error("Email send failed to {}: {}", to, e.getMessage());

        }

    }
 
    @Async

    public void sendCredentials(String toEmail, String name, String password) {

        send(toEmail,

            "Your Urban Issue Tracker Account",

            "Hello " + name + ",\n\n" +

            "Your account has been created.\n" +

            "Email: " + toEmail + "\n" +

            "Temporary Password: " + password + "\n\n" +

            "Please log in and change your password immediately.\n\n" +

            "Urban Issue Tracker Team");

    }
 
    @Async

    public void sendStatusUpdate(String toEmail, String citizenName, Long issueId, String newStatus, String category) {

        send(toEmail,

            "Issue #" + issueId + " Status Updated",

            "Hello " + citizenName + ",\n\n" +

            "Your issue #" + issueId + " (" + category + ") has been updated to: " + newStatus + "\n\n" +

            "Log in to view details.\n\nUrban Issue Tracker Team");

    }
 
    @Async

    public void sendAssignmentNotification(String toEmail, String engineerName, Long issueId, String category, String address) {

        send(toEmail,

            "New Issue Assigned: #" + issueId,

            "Hello " + engineerName + ",\n\n" +

            "A new issue has been assigned to you.\n" +

            "Issue ID: #" + issueId + "\nCategory: " + category + "\nLocation: " + address + "\n\n" +

            "Please log in to update the issue.\n\nUrban Issue Tracker Team");

    }
 
    @Async

    public void sendEscalationAlert(String toEmail, String officerName, Long issueId, String reason) {

        send(toEmail,

            "Issue #" + issueId + " Escalated",

            "Hello " + officerName + ",\n\n" +

            "Issue #" + issueId + " has been escalated.\n" +

            "Reason: " + reason + "\n\n" +

            "Please log in to reassign.\n\nUrban Issue Tracker Team");

    }
 
    @Async

    public void sendSendBackNotification(String toEmail, String engineerName, Long issueId, String comment) {

        send(toEmail,

            "Issue #" + issueId + " Sent Back for Rework",

            "Hello " + engineerName + ",\n\n" +

            "Issue #" + issueId + " has been sent back.\n" +

            "Comment: " + comment + "\n\n" +

            "Please revisit and upload updated proof.\n\nUrban Issue Tracker Team");

    }

}
 