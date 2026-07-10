package com.sharearide.email.impl;

import com.sharearide.email.EmailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Test-profile stand-in so the application context loads without a live SMTP/SES/ACS dependency. */
@Component
@Profile("test")
public class NoOpEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(NoOpEmailSender.class);

    @Override
    public void send(String toEmail, String subject, String body) {
        log.debug("Skipping email delivery in test profile: to={}, subject={}", toEmail, subject);
    }
}
