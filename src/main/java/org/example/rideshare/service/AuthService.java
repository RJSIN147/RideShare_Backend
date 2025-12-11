package org.example.rideshare.service;

import org.example.rideshare.dto.AuthResponse;
import org.example.rideshare.dto.LoginRequest;
import org.example.rideshare.dto.RegisterRequest;
import org.example.rideshare.exception.BadRequestException;
import org.example.rideshare.model.User;
import org.example.rideshare.repository.UserRepository;
import org.example.rideshare.util.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

// Auth service
@Service
public class AuthService {

    private final UserRepository userDataRepo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtHelper;
    private static final Set<String> VALID_ROLES = Set.of("ROLE_USER", "ROLE_DRIVER");

    public AuthService(UserRepository userDataRepo, PasswordEncoder encoder, JwtUtil jwtHelper) {
        this.userDataRepo = userDataRepo;
        this.encoder = encoder;
        this.jwtHelper = jwtHelper;
    }

    public AuthResponse register(RegisterRequest request) {
        checkUsernameExists(request.getUsername());
        validateRole(request.getRole());

        User newUser = buildUser(request);
        User savedUser = userDataRepo.save(newUser);

        String jwtToken = jwtHelper.generateToken(savedUser.getUsername(), savedUser.getUserRole());
        return buildAuthResponse(jwtToken, savedUser);
    }

    public AuthResponse login(LoginRequest request) {
        User foundUser = findUserByUsername(request.getUsername());
        validatePassword(request.getPassword(), foundUser.getPasswordHash());

        String jwtToken = jwtHelper.generateToken(foundUser.getUsername(), foundUser.getUserRole());
        return buildAuthResponse(jwtToken, foundUser);
    }

    private void checkUsernameExists(String username) {
        if (userDataRepo.existsByUsername(username)) {
            throw new BadRequestException("Username already exists");
        }
    }

    private void validateRole(String role) {
        if (!VALID_ROLES.contains(role)) {
            throw new BadRequestException("Role must be ROLE_USER or ROLE_DRIVER");
        }
    }

    private User buildUser(RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(encoder.encode(request.getPassword()));
        user.setUserRole(request.getRole());
        return user;
    }

    private User findUserByUsername(String username) {
        return userDataRepo.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));
    }

    private void validatePassword(String plainPassword, String hash) {
        if (!encoder.matches(plainPassword, hash)) {
            throw new BadCredentialsException("Invalid username or password");
        }
    }

    private AuthResponse buildAuthResponse(String token, User user) {
        return new AuthResponse(token, user.getUsername(), user.getUserRole());
    }
}

