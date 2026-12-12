package com.courseregdiu.auth.service;

import com.courseregdiu.auth.dto.GoogleLoginRequest;
import com.courseregdiu.auth.dto.LoginRequest;
import com.courseregdiu.auth.dto.LoginResponse;
import com.courseregdiu.auth.dto.UserMeResponse;

import java.util.UUID;

/**
 * Abstraction for email/password authentication, Google OAuth verification, and user profile resolution.
 */
public interface AuthenticationService {
    LoginResponse login(LoginRequest request);
    LoginResponse loginWithGoogle(GoogleLoginRequest request);
    UserMeResponse getCurrentUser(UUID userId);
}
