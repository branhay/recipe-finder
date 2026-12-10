package com.brandonsimon.recipefinder.service;

import com.brandonsimon.recipefinder.dto.RegistrationForm;
import com.brandonsimon.recipefinder.model.User;
import com.brandonsimon.recipefinder.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Errors;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No user " + username));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .roles("USER")
                .build();
    }

    /** Adds field errors for anything bean validation can't check (uniqueness, matching passwords). */
    @Transactional(readOnly = true)
    public void validateRegistration(RegistrationForm form, Errors errors) {
        if (form.getUsername() != null && userRepository.existsByUsernameIgnoreCase(form.getUsername().trim())) {
            errors.rejectValue("username", "taken", "That username is already taken");
        }
        if (form.getEmail() != null && userRepository.existsByEmailIgnoreCase(form.getEmail().trim())) {
            errors.rejectValue("email", "taken", "An account with this email already exists");
        }
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            errors.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
    }

    @Transactional
    public User register(RegistrationForm form) {
        User user = new User(form.getUsername().trim(),
                form.getEmail().trim().toLowerCase(),
                passwordEncoder.encode(form.getPassword()));
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User require(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No user " + username));
    }
}
