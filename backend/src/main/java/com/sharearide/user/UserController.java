package com.sharearide.user;

import com.sharearide.security.CurrentUser;
import com.sharearide.user.dto.UpdateUserRequest;
import com.sharearide.user.dto.UserResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserResponse me(@CurrentUser UUID userId) {
        return UserResponse.from(userService.getById(userId));
    }

    @PatchMapping("/me")
    public UserResponse updateMe(@CurrentUser UUID userId, @Valid @RequestBody UpdateUserRequest request) {
        return UserResponse.from(userService.update(userId, request));
    }
}
