package com.digambarsoftwaresolutions.auth.service;


import com.digambarsoftwaresolutions.auth.dto.requestdto.ChangePasswordRequest;
import com.digambarsoftwaresolutions.auth.dto.requestdto.GoogleAuthRequestDTO;
import com.digambarsoftwaresolutions.auth.dto.requestdto.LoginRequest;
import com.digambarsoftwaresolutions.auth.dto.requestdto.RegisterRequest;
import com.digambarsoftwaresolutions.auth.dto.responsedto.AuthResponse;
import com.digambarsoftwaresolutions.auth.entity.SubscriptionPlan;
import com.digambarsoftwaresolutions.auth.entity.UserEntity;

import java.util.List;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse googleAuth(GoogleAuthRequestDTO request);
    UserEntity getUserById(Long userId);
    UserEntity getUserByEmail(String email);
//    UserEntity updateProfile(Long userId, ProfileUpdateRequest request);
    void changePassword(Long userId, ChangePasswordRequest request);
    UserEntity updateSubscription(Long userId, SubscriptionPlan plan);
    void deactivateAccount(Long userId);
    List<UserEntity> getAllUsers();
    List<UserEntity> getUsersByPlan(SubscriptionPlan plan);
    void deleteUser(Long userId);
    void suspendUser(Long userId);
    void reactivateUser(Long userId);
}
