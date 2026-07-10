package com.sharearide.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.sharearide.auth.dto.AuthResponse;
import com.sharearide.auth.dto.GoogleAuthRequest;
import com.sharearide.common.SupportedLocale;
import com.sharearide.security.google.GoogleIdTokenVerifierService;
import com.sharearide.security.jwt.JwtService;
import com.sharearide.user.User;
import com.sharearide.user.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final GoogleIdTokenVerifierService verifierService = mock(GoogleIdTokenVerifierService.class);
    private final JwtService jwtService = mock(JwtService.class);

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, verifierService, jwtService);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any(), any())).thenReturn("signed.jwt.token");
    }

    @Test
    void createsANewUserWithLocaleFromTheRequestOnFirstLogin() {
        when(verifierService.verify("valid-id-token")).thenReturn(payload("sub-123", "new@example.com", "New User"));
        when(userRepository.findByGoogleSub("sub-123")).thenReturn(Optional.empty());

        AuthResponse response = authService.loginWithGoogle(new GoogleAuthRequest("valid-id-token", "de"));

        assertThat(response.token()).isEqualTo("signed.jwt.token");
        assertThat(response.user().email()).isEqualTo("new@example.com");
        assertThat(response.user().displayName()).isEqualTo("New User");
        assertThat(response.user().preferredLocale()).isEqualTo(SupportedLocale.DE);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void reusesTheExistingUserAndKeepsTheirLocaleOnReturningLogin() {
        User existing = new User();
        existing.setGoogleSub("sub-456");
        existing.setEmail("old@example.com");
        existing.setDisplayName("Old Name");
        existing.setPreferredLocale(SupportedLocale.IT);

        when(verifierService.verify("valid-id-token")).thenReturn(payload("sub-456", "old@example.com", "Old Name"));
        when(userRepository.findByGoogleSub("sub-456")).thenReturn(Optional.of(existing));

        AuthResponse response = authService.loginWithGoogle(new GoogleAuthRequest("valid-id-token", "fr"));

        // Locale is only seeded on first login; a returning user's stored preference must survive.
        assertThat(response.user().preferredLocale()).isEqualTo(SupportedLocale.IT);
    }

    private GoogleIdToken.Payload payload(String subject, String email, String name) {
        GoogleIdToken.Payload payload = new GoogleIdToken.Payload();
        payload.setSubject(subject);
        payload.setEmail(email);
        payload.setEmailVerified(true);
        payload.set("name", name);
        payload.set("picture", "https://example.com/avatar.png");
        return payload;
    }
}
