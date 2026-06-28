package com.identity.verification.config;

import com.identity.verification.model.User;
import com.identity.verification.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;
        createUser("John", "Smith", "john.smith@example.com", "password123", User.Role.CUSTOMER);
        createUser("Jane", "Doe", "jane.doe@example.com", "password123", User.Role.CUSTOMER);
        createUser("operator", "user", "operator@idverify.com", "admin123", User.Role.OPERATOR);
        createUser("admin", "user", "admin@idverify.com", "admin123", User.Role.ADMIN);
    }

    private void createUser(String first, String last, String email, String pass, User.Role role) {
        User u = new User();
        u.setFirstName(first); u.setLastName(last);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(pass));
        u.setRole(role);
        u.setActive(true);
        u.setEmailVerified(true);
        userRepository.save(u);
    }
}
