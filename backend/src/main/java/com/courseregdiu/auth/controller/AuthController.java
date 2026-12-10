package com.courseregdiu.auth.controller;

import com.courseregdiu.auth.dto.GoogleLoginRequest;
import com.courseregdiu.auth.dto.LoginRequest;
import com.courseregdiu.auth.dto.LoginResponse;
import com.courseregdiu.auth.dto.UserMeResponse;
import com.courseregdiu.auth.service.AuthenticationService;
import com.courseregdiu.common.response.ApiResponse;
import com.courseregdiu.security.AuthenticatedUser;
import com.courseregdiu.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String JWT_COOKIE_NAME = "diu_jwt";

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authenticationService.login(request);
        ResponseCookie cookie = buildJwtCookie(response.accessToken(), Duration.ofMillis(response.expiresInMs()));
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.ok("Signed in successfully.", response));
    }

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<LoginResponse>> loginWithGoogle(@Valid @RequestBody GoogleLoginRequest request) {
        LoginResponse response = authenticationService.loginWithGoogle(request);
        ResponseCookie cookie = buildJwtCookie(response.accessToken(), Duration.ofMillis(response.expiresInMs()));
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.ok("Google sign-in verified.", response));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Map<String, String>>> logout() {
        ResponseCookie cleared = buildJwtCookie("", Duration.ZERO);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .body(ApiResponse.ok("Logged out successfully.", Map.of("status", "logged_out")));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserMeResponse>> me() {
        AuthenticatedUser currentUser = SecurityUtils.requireCurrentUser();
        UserMeResponse response = authenticationService.getCurrentUser(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    private ResponseCookie buildJwtCookie(String token, Duration maxAge) {
        return ResponseCookie.from(JWT_COOKIE_NAME, token)
                .httpOnly(true)
                .path("/")
                .sameSite("Lax")
                .maxAge(maxAge)
                .build();
    }
}
