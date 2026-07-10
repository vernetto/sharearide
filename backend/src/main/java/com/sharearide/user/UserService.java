package com.sharearide.user;

import com.sharearide.common.exception.NotFoundException;
import com.sharearide.user.dto.UpdateUserRequest;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getById(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
    }

    @Transactional
    public User update(UUID id, UpdateUserRequest request) {
        User user = getById(id);
        if (request.displayName() != null && !request.displayName().isBlank()) {
            user.setDisplayName(request.displayName());
        }
        if (request.preferredLocale() != null) {
            user.setPreferredLocale(request.preferredLocale());
        }
        return userRepository.save(user);
    }
}
