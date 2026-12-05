package com.example.thesistrack.service;

import com.example.thesistrack.exception.BusinessRuleException;
import com.example.thesistrack.exception.ResourceNotFoundException;
import com.example.thesistrack.model.User;
import com.example.thesistrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Shared by supervisor and student profile pages. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User find(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    @Transactional
    public void updateName(String email, String name) {
        if (name == null || name.isBlank()) throw new BusinessRuleException("Name is required");
        User user = find(email);
        user.setName(name.trim());
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(String email, String current, String newPassword, String confirm) {
        User user = find(email);
        if (!passwordEncoder.matches(current, user.getPassword())) {
            throw new BusinessRuleException("Current password is wrong");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessRuleException("New password must be at least 6 characters");
        }
        if (!newPassword.equals(confirm)) {
            throw new BusinessRuleException("New password and confirm password do not match");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new BusinessRuleException("New password must be different from the current one");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}