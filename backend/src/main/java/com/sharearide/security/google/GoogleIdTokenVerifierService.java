package com.sharearide.security.google;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.sharearide.common.exception.BadRequestException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Verifies Google ID tokens sent by the frontend (via Google Identity Services) against Google's
 * JWKS. {@link GoogleIdTokenVerifier} handles fetching/caching/rotating Google's public keys
 * internally, so signature, issuer, audience and expiry are all checked by {@link #verify}.
 */
@Service
public class GoogleIdTokenVerifierService {

    private final GoogleIdTokenVerifier verifier;

    public GoogleIdTokenVerifierService(@Value("${app.google.client-id}") String googleClientId) {
        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(googleClientId))
                .build();
    }

    public GoogleIdToken.Payload verify(String idTokenString) {
        GoogleIdToken idToken;
        try {
            idToken = verifier.verify(idTokenString);
        } catch (GeneralSecurityException | java.io.IOException | IllegalArgumentException e) {
            throw new BadRequestException("Invalid Google ID token");
        }
        if (idToken == null) {
            throw new BadRequestException("Invalid Google ID token");
        }
        return idToken.getPayload();
    }
}
