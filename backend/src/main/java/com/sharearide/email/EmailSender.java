package com.sharearide.email;

/**
 * Cloud-agnostic email delivery. Application code depends only on this interface; the active
 * Spring profile (local/aws/azure) determines which provider actually sends the message.
 */
public interface EmailSender {
    void send(String toEmail, String subject, String body);
}
