package com.sharearide.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.sharearide.auth.dto.AuthResponse;
import com.sharearide.auth.dto.GoogleAuthRequest;
import com.sharearide.common.SupportedLocale;
import com.sharearide.security.google.GoogleIdTokenVerifierService;
import com.sharearide.security.jwt.JwtService;
import com.sharearide.user.User;
import com.sharearide.user.UserRepository;
import com.sharearide.user.dto.UserResponse;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final GoogleIdTokenVerifierService googleIdTokenVerifierService;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            GoogleIdTokenVerifierService googleIdTokenVerifierService,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.googleIdTokenVerifierService = googleIdTokenVerifierService;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse loginWithGoogle(GoogleAuthRequest request) {
        GoogleIdToken.Payload payload = googleIdTokenVerifierService.verify(request.idToken());
        String googleSub = payload.getSubject();

        Optional<User> existingUser = userRepository.findByGoogleSub(googleSub);
        boolean isNewUser = existingUser.isEmpty();
        User user = existingUser.orElseGet(User::new);

        user.setGoogleSub(googleSub);
        user.setEmail(payload.getEmail());
        user.setEmailVerified(Boolean.TRUE.equals(payload.getEmailVerified()));
        Object name = payload.get("name");
        user.setDisplayName(name != null ? name.toString() : payload.getEmail());
        Object picture = payload.get("picture");
        user.setAvatarUrl(picture != null ? picture.toString() : null);
        if (isNewUser) {
            user.setPreferredLocale(SupportedLocale.fromLanguageTagOrDefault(request.locale()));
        }
        user.setLastLoginAt(Instant.now());
        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, UserResponse.from(user));
    }
}
