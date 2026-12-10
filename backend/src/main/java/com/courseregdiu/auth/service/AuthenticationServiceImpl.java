package com.courseregdiu.auth.service;

import com.courseregdiu.admin.entity.Admin;
import com.courseregdiu.advisor.entity.Advisor;
import com.courseregdiu.audit.service.AuditLogService;
import com.courseregdiu.auth.dto.GoogleLoginRequest;
import com.courseregdiu.auth.dto.LoginRequest;
import com.courseregdiu.auth.dto.LoginResponse;
import com.courseregdiu.auth.dto.UserMeResponse;
import com.courseregdiu.auth.entity.AuthorizedEmail;
import com.courseregdiu.auth.repository.AuthorizedEmailRepository;
import com.courseregdiu.common.exception.InvalidCredentialsException;
import com.courseregdiu.common.exception.ResourceNotFoundException;
import com.courseregdiu.common.exception.UnauthorizedAccessException;
import com.courseregdiu.enums.UserRole;
import com.courseregdiu.security.JwtTokenProvider;
import com.courseregdiu.settings.service.SystemSettingService;
import com.courseregdiu.student.entity.Student;
import com.courseregdiu.student.repository.StudentRepository;
import com.courseregdiu.user.entity.BaseUser;
import com.courseregdiu.user.repository.BaseUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private static final String ALLOWED_DOMAIN = "@diu.edu.bd";

    private final BaseUserRepository baseUserRepository;
    private final StudentRepository studentRepository;
    private final AuthorizedEmailRepository authorizedEmailRepository;
    private final SystemSettingService systemSettingService;
    private final AuditLogService auditLogService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RestClient restClient = RestClient.create();

    @Value("${app.auth.allow-mock-google:false}")
    private boolean allowMockGoogle;

    @Value("${app.auth.google-client-id:}")
    private String googleClientId;

    public AuthenticationServiceImpl(
            BaseUserRepository baseUserRepository,
            StudentRepository studentRepository,
            AuthorizedEmailRepository authorizedEmailRepository,
            SystemSettingService systemSettingService,
            AuditLogService auditLogService,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider
    ) {
        this.baseUserRepository = baseUserRepository;
        this.studentRepository = studentRepository;
        this.authorizedEmailRepository = authorizedEmailRepository;
        this.systemSettingService = systemSettingService;
        this.auditLogService = auditLogService;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        AuthorizedEmail authRecord = authorizedEmailRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null);
        if (authRecord != null && !authRecord.isActive()) {
            throw new UnauthorizedAccessException("Email authorization has been revoked by an administrator.");
        }

        BaseUser user = baseUserRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElse(authRecord != null ? authRecord.getUser() : null);
        if (user == null) {
            throw new InvalidCredentialsException("Invalid email or password.");
        }

        if (user.getRole() != UserRole.ADMIN && !systemSettingService.isEmailAuthEnabled()) {
            throw new UnauthorizedAccessException("Email/password authentication is currently disabled by the administrator.");
        }

        if (!user.isActiveForLogin()) {
            throw new UnauthorizedAccessException("This account is not enabled for login.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password.");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), normalizedEmail, user.getRole());
        auditLogService.log(user.getId(), normalizedEmail, "LOGIN_PASSWORD", "user", user.getId().toString(), null, null);
        return new LoginResponse(token, "Bearer", jwtTokenProvider.getExpirationMs(), toUserMeResponse(user));
    }

    @Override
    @Transactional
    public LoginResponse loginWithGoogle(GoogleLoginRequest request) {
        String email;
        String fullName;
        String avatarUrl = request.getAvatarUrl();

        if (request.getIdToken() != null && !request.getIdToken().isBlank()) {
            Map<String, Object> tokenInfo;
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> fetched = restClient.get()
                        .uri("https://oauth2.googleapis.com/tokeninfo?id_token={token}", request.getIdToken())
                        .retrieve()
                        .body(Map.class);
                tokenInfo = fetched;
            } catch (Exception ex) {
                throw new InvalidCredentialsException("Invalid or expired Google ID token.");
            }
            if (tokenInfo == null || tokenInfo.get("email") == null) {
                throw new InvalidCredentialsException("Invalid Google ID token.");
            }
            String emailVerified = String.valueOf(tokenInfo.getOrDefault("email_verified", "false"));
            if (!"true".equalsIgnoreCase(emailVerified)) {
                throw new InvalidCredentialsException("Google email address is not verified.");
            }
            String issuer = String.valueOf(tokenInfo.getOrDefault("iss", ""));
            if (!"https://accounts.google.com".equals(issuer) && !"accounts.google.com".equals(issuer)) {
                throw new InvalidCredentialsException("Invalid Google token issuer.");
            }
            String expStr = tokenInfo.get("exp") != null ? String.valueOf(tokenInfo.get("exp")) : null;
            if (expStr == null || Long.parseLong(expStr) <= java.time.Instant.now().getEpochSecond()) {
                throw new InvalidCredentialsException("Google ID token has expired.");
            }
            if (googleClientId == null || googleClientId.isBlank()) {
                throw new InvalidCredentialsException("Google OAuth client ID is not configured on the server.");
            }
            String audience = String.valueOf(tokenInfo.getOrDefault("aud", ""));
            if (!googleClientId.trim().equals(audience)) {
                throw new InvalidCredentialsException("Google ID token audience mismatch.");
            }
            email = String.valueOf(tokenInfo.get("email")).trim().toLowerCase();
            fullName = tokenInfo.get("name") != null ? String.valueOf(tokenInfo.get("name")) : email.split("@")[0];
            if (tokenInfo.get("picture") != null) {
                avatarUrl = String.valueOf(tokenInfo.get("picture"));
            }
        } else if (allowMockGoogle && request.getEmail() != null && !request.getEmail().isBlank()) {
            email = request.getEmail().trim().toLowerCase();
            fullName = (request.getFullName() != null && !request.getFullName().isBlank())
                    ? request.getFullName().trim()
                    : email.split("@")[0];
        } else {
            throw new InvalidCredentialsException("Google ID token is required.");
        }

        BaseUser resolvedUser = null;
        AuthorizedEmail authRecord = authorizedEmailRepository.findByEmailIgnoreCase(email).orElse(null);
        if (authRecord != null) {
            if (!authRecord.isActive()) {
                throw new UnauthorizedAccessException("Email authorization has been revoked by an administrator.");
            }
            resolvedUser = authRecord.getUser();
        } else {
            if (!email.endsWith(ALLOWED_DOMAIN)) {
                throw new UnauthorizedAccessException("Only verified @diu.edu.bd accounts or admin-authorized personal emails may sign in.");
            }
            resolvedUser = baseUserRepository.findByEmailIgnoreCase(email).orElse(null);
            if (resolvedUser == null) {
                // Auto-provision new DIU student requiring onboarding
                Student newStudent = new Student(
                        fullName,
                        email,
                        passwordEncoder.encode(UUID.randomUUID().toString()),
                        "CSE",
                        "PENDING-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                        "72",
                        BigDecimal.ZERO,
                        0,
                        null
                );
                newStudent.setOnboardingCompleted(false);
                if (avatarUrl != null) {
                    newStudent.setAvatarUrl(avatarUrl);
                }
                resolvedUser = studentRepository.save(newStudent);
            }
        }

        if (!resolvedUser.isActiveForLogin()) {
            throw new UnauthorizedAccessException("This account is currently deactivated.");
        }

        String token = jwtTokenProvider.generateToken(resolvedUser.getId(), email, resolvedUser.getRole());
        auditLogService.log(resolvedUser.getId(), email, "LOGIN_GOOGLE", "user", resolvedUser.getId().toString(), null, null);
        return new LoginResponse(token, "Bearer", jwtTokenProvider.getExpirationMs(), toUserMeResponse(resolvedUser));
    }

    @Override
    @Transactional(readOnly = true)
    public UserMeResponse getCurrentUser(UUID userId) {
        BaseUser user = baseUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
        return toUserMeResponse(user);
    }

    public static UserMeResponse toUserMeResponse(BaseUser user) {
        if (user instanceof Student student) {
            return new UserMeResponse(
                    student.getId(),
                    student.getStudentId(),
                    student.getFullName(),
                    student.getEmail(),
                    student.getRole().getDbValue(),
                    student.getDepartment(),
                    student.getBatch(),
                    student.getCgpa(),
                    student.getCompletedCredits(),
                    student.getPhone(),
                    student.getAvatarUrl(),
                    student.isOnboardingCompleted()
            );
        }
        if (user instanceof Advisor advisor) {
            return new UserMeResponse(
                    advisor.getId(),
                    advisor.getFacultyId(),
                    advisor.getFullName(),
                    advisor.getEmail(),
                    advisor.getRole().getDbValue(),
                    advisor.getDepartment(),
                    null,
                    null,
                    null,
                    advisor.getPhone(),
                    advisor.getAvatarUrl(),
                    advisor.isOnboardingCompleted()
            );
        }
        if (user instanceof Admin admin) {
            return new UserMeResponse(
                    admin.getId(),
                    admin.getAdminCode(),
                    admin.getFullName(),
                    admin.getEmail(),
                    admin.getRole().getDbValue(),
                    admin.getDepartment(),
                    null,
                    null,
                    null,
                    admin.getPhone(),
                    admin.getAvatarUrl(),
                    true
            );
        }
        return new UserMeResponse(
                user.getId(),
                null,
                user.getFullName(),
                user.getEmail(),
                user.getRole().getDbValue(),
                user.getDepartment(),
                null,
                null,
                null,
                user.getPhone(),
                user.getAvatarUrl(),
                user.isOnboardingCompleted()
        );
    }
}
