package com.digambarsoftwaresolutions.auth.service.impl;

import com.digambarsoftwaresolutions.auth.dto.requestdto.ChangePasswordRequest;
import com.digambarsoftwaresolutions.auth.dto.requestdto.GoogleAuthRequestDTO;
import com.digambarsoftwaresolutions.auth.dto.requestdto.LoginRequest;
import com.digambarsoftwaresolutions.auth.dto.requestdto.RegisterRequest;
import com.digambarsoftwaresolutions.auth.dto.responsedto.AuthResponse;
import com.digambarsoftwaresolutions.auth.entity.Provider;
import com.digambarsoftwaresolutions.auth.entity.Role;
import com.digambarsoftwaresolutions.auth.entity.SubscriptionPlan;
import com.digambarsoftwaresolutions.auth.entity.UserEntity;
import com.digambarsoftwaresolutions.auth.exception.BadRequestException;
import com.digambarsoftwaresolutions.auth.exception.ResourceNotFoundException;
import com.digambarsoftwaresolutions.auth.exception.UnauthorizedException;
import com.digambarsoftwaresolutions.auth.repository.UserRepository;
import com.digambarsoftwaresolutions.auth.security.JwtUtil;
import com.digambarsoftwaresolutions.auth.service.AuthService;
import com.digambarsoftwaresolutions.auth.service.GoogleTokenVerifierService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final GoogleTokenVerifierService googleTokenVerifierService;

    @Override @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail()))
            throw new BadRequestException("Email already registered: " + request.getEmail());
        UserEntity user = UserEntity.builder()
                .fullName(request.getFullName()).email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER).provider(Provider.LOCAL)
                .subscription(SubscriptionPlan.FREE).isActive(true).build();
        user = userRepository.save(user);
        String token = jwtUtil.generateToken(user.getEmail(), user.getUserId(), user.getRole().name(), user.getSubscription().name());
        return AuthResponse.builder().token(token).tokenType("Bearer").userId(user.getUserId())
                .fullName(user.getFullName()).email(user.getEmail()).role(user.getRole())
                .subscription(user.getSubscription()).message("Registration successful").build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword()))
            throw new UnauthorizedException("Invalid email or password");
        if (!user.getIsActive()) throw new UnauthorizedException("Account is deactivated. Contact admin.");
        String token = jwtUtil.generateToken(user.getEmail(), user.getUserId(), user.getRole().name(), user.getSubscription().name());
        return AuthResponse.builder().token(token).tokenType("Bearer").userId(user.getUserId())
                .fullName(user.getFullName()).email(user.getEmail()).role(user.getRole())
                .subscription(user.getSubscription()).message("Login successful").build();
    }

    @Override @Transactional
    public AuthResponse googleAuth(GoogleAuthRequestDTO request) {
        GoogleIdToken.Payload payload = googleTokenVerifierService.verify(request.getCredential());
        if (payload == null) {
            throw new UnauthorizedException("Invalid Google token");
        }

        String email = payload.getEmail();
        String firstName = (String) payload.get("given_name");
        String lastName = (String) payload.get("family_name");

        if (firstName == null) firstName = "Google";
        if (lastName == null) lastName = "User";
        String fullName = firstName + " " + lastName;

        Optional<UserEntity> existingUser = userRepository.findByEmail(email);
        UserEntity user;

        if (existingUser.isPresent()) {
            user = existingUser.get();
            if (!user.getIsActive()) throw new UnauthorizedException("Account is deactivated. Contact admin.");
            if (Provider.LOCAL.equals(user.getProvider())) {
                user.setProvider(Provider.GOOGLE);
                user = userRepository.save(user);
            }
        } else {
            user = UserEntity.builder()
                    .email(email)
                    .fullName(fullName)
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .role(Role.USER)
                    .provider(Provider.GOOGLE)
                    .subscription(SubscriptionPlan.FREE)
                    .isActive(true)
                    .build();
            user = userRepository.save(user);
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getUserId(), user.getRole().name(), user.getSubscription().name());
        return AuthResponse.builder().token(token).tokenType("Bearer").userId(user.getUserId())
                .fullName(user.getFullName()).email(user.getEmail()).role(user.getRole())
                .subscription(user.getSubscription()).message("Google login successful").build();
    }

    @Override
    public UserEntity getUserById(Long userId) {
        return userRepository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
    }

    @Override
    public UserEntity getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    @Override @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        UserEntity user = getUserById(userId);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword()))
            throw new BadRequestException("Current password is incorrect");
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override @Transactional
    public UserEntity updateSubscription(Long userId, SubscriptionPlan plan) {
        UserEntity user = getUserById(userId);
        user.setSubscription(plan);
        return userRepository.save(user);
    }

    @Override @Transactional
    public void deactivateAccount(Long userId) { UserEntity u = getUserById(userId); u.setIsActive(false); userRepository.save(u); }
    @Override
    public List<UserEntity> getAllUsers() { return userRepository.findAll(); }
    @Override
    public List<UserEntity> getUsersByPlan(SubscriptionPlan plan) { return userRepository.findBySubscription(plan); }
    @Override @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) throw new ResourceNotFoundException("User not found with ID: " + userId);
        userRepository.deleteById(userId);
    }
    @Override @Transactional
    public void suspendUser(Long userId) { UserEntity u = getUserById(userId); u.setIsActive(false); userRepository.save(u); }
    @Override @Transactional
    public void reactivateUser(Long userId) { UserEntity u = getUserById(userId); u.setIsActive(true); userRepository.save(u); }
}
