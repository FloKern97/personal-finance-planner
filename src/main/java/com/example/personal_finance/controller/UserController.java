package com.example.personal_finance.controller;

import com.example.personal_finance.model.User;
import com.example.personal_finance.security.SecurityUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/private/user")
public class UserController {

    UserController() {}

    @GetMapping()
    public UserResponse getUser() {
        User user = SecurityUtils.getCurrentUser();

        return new UserResponse(user.getId(), user.getEmail());
    }

    private record UserResponse(Long id, String email) {}
}
