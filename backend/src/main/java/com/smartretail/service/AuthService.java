package com.smartretail.service;

import com.smartretail.dto.AuthDTO;
import com.smartretail.model.User;
import com.smartretail.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class AuthService {

    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthDTO.UserProfile signup(AuthDTO.SignupRequest request) {
        require(request.getName(), "Name");
        require(request.getEmail(), "Email");
        require(request.getPassword(), "Password");
        require(request.getPhone(), "Phone");
        require(request.getShopName(), "Shop name");
        require(request.getAddress(), "Address");

        String email = request.getEmail().trim();
        if (!email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Please enter a valid email.");
        }
        if (request.getPassword().length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already registered.");
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPasswordHash(hashPassword(request.getPassword()));
        user.setPhone(request.getPhone().trim());
        user.setShopName(request.getShopName().trim());
        user.setAddress(request.getAddress().trim());

        User saved = userRepository.save(user);
        return toProfile(saved);
    }

    public AuthDTO.UserProfile login(AuthDTO.LoginRequest request, HttpSession session) {
        require(request.getEmail(), "Email");
        require(request.getPassword(), "Password");

        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));

        if (!verifyPassword(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        session.setAttribute("userId", user.getId());
        return toProfile(user);
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }

    public AuthDTO.UserProfile getProfile(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("Please login to continue.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Please login to continue."));
        return toProfile(user);
    }

    private AuthDTO.UserProfile toProfile(User user) {
        AuthDTO.UserProfile profile = new AuthDTO.UserProfile();
        profile.setName(user.getName());
        profile.setPhone(user.getPhone());
        profile.setShopName(user.getShopName());
        profile.setAddress(user.getAddress());
        return profile;
    }

    private void require(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    // Password stored as salt:hash (never plain text).
    private String hashPassword(String password) {
        try {
            byte[] salt = new byte[16];
            RANDOM.nextBytes(salt);
            byte[] hash = pbkdf2(password.toCharArray(), salt);
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to secure password.", e);
        }
    }

    private boolean verifyPassword(String rawPassword, String stored) {
        try {
            String[] parts = stored.split(":");
            if (parts.length != 2) return false;

            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expected = Base64.getDecoder().decode(parts[1]);
            byte[] actual = pbkdf2(rawPassword.toCharArray(), salt);
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception e) {
            return false;
        }
    }

    private byte[] pbkdf2(char[] password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
