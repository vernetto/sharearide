package com.sharearide.email.impl;

import com.azure.communication.email.EmailClient;
import com.azure.communication.email.EmailClientBuilder;
import com.azure.communication.email.models.EmailMessage;
import com.azure.communication.email.models.EmailSendResult;
import com.azure.core.util.polling.SyncPoller;
import com.sharearide.email.EmailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Azure delivery via Communication Services Email. */
@Component
@Profile("azure")
public class AcsEmailSender implements EmailSender {

    private final EmailClient emailClient;
    private final String fromAddress;

    public AcsEmailSender(
            @Value("${app.azure.communication-connection-string}") String connectionString,
            @Value("${app.mail.from-address}") String fromAddress) {
        this.emailClient = new EmailClientBuilder()
                .connectionString(connectionString)
                .buildClient();
        this.fromAddress = fromAddress;
    }

    @Override
    public void send(String toEmail, String subject, String body) {
        EmailMessage message = new EmailMessage()
                .setSenderAddress(fromAddress)
                .setToRecipients(toEmail)
                .setSubject(subject)
                .setBodyPlainText(body);
        SyncPoller<EmailSendResult, EmailSendResult> poller = emailClient.beginSend(message);
        poller.waitForCompletion();
    }
}
