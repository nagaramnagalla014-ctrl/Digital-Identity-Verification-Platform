package com.identity.verification.service;

import com.identity.verification.config.JwtTokenProvider;
import com.identity.verification.dto.JwtResponse;
import com.identity.verification.dto.LoginRequest;
import com.identity.verification.dto.RegisterRequest;
import com.identity.verification.exception.IdentityVerificationException;
import com.identity.verification.model.User;
import com.identity.verification.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtTokenProvider tokenProvider;
    @Autowired private RedisService redisService;

    public JwtResponse login(LoginRequest req) {
        String rateLimitKey = "login_attempts:" + req.getEmail();
        Long attempts = redisService.increment(rateLimitKey);
        if (attempts == 1) redisService.expire(rateLimitKey, 900);
        if (attempts > 5) throw new IdentityVerificationException("Too many login attempts. Try again in 15 minutes.");

        User user = userRepository.findByEmail(req.getEmail())
            .orElseThrow(() -> new IdentityVerificationException("Invalid email or password"));
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword()))
            throw new IdentityVerificationException("Invalid email or password");
        if (!user.isActive()) throw new IdentityVerificationException("Account is deactivated");

        redisService.delete(rateLimitKey);
        String token = tokenProvider.generateToken(user.getEmail());
        return new JwtResponse(token, user.getId(), user.getEmail(),
            user.getFirstName(), user.getLastName(), user.getRole().name());
    }

    public User register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail()))
            throw new IdentityVerificationException("Email already in use");
        User user = new User();
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setPhone(req.getPhone());
        user.setRole(User.Role.CUSTOMER);
        return userRepository.save(user);
    }

    public User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new IdentityVerificationException("User not found"));
    }
}
