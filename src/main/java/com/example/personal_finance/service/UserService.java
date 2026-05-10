package com.example.personal_finance.service;

import com.example.personal_finance.model.User;
import com.example.personal_finance.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class UserService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(User user) {
        String email = this.normalizeAndValidateEmail(user.getEmail());
        user.setEmail(email);

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Setting a password is required");
        }

        if (this.userRepository.findByEmail(email).isPresent()) {
            // Do not expose existing email
            throw new IllegalArgumentException("An error occured, please try again later");
        }

        String hashedPassword = this.passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);

        try {
            this.userRepository.save(user);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e.getCause());
        }

        return user;
    }

    public User login(User user) {
        String email = this.normalizeAndValidateEmail(user.getEmail());

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            return null;
        }

        Optional<User> existingUser = this.userRepository.findByEmail(email);

        if (existingUser.isPresent()
                && this.passwordEncoder.matches(user.getPassword(), existingUser.get().getPassword())) {
            return existingUser.get();
        }

        return null;
    }

    private String normalizeAndValidateEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Gueltige E-Mail-Adresse erforderlich");
        }

        String normalizedEmail = email.trim().toLowerCase();

        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException("Gueltige E-Mail-Adresse erforderlich");
        }

        return normalizedEmail;
    }
}
