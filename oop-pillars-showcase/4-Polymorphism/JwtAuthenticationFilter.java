package com.courseregdiu.security;

import com.courseregdiu.auth.entity.AuthorizedEmail;
import com.courseregdiu.auth.repository.AuthorizedEmailRepository;
import com.courseregdiu.enums.UserRole;
import com.courseregdiu.user.entity.BaseUser;
import com.courseregdiu.user.repository.BaseUserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Extracts and verifies Bearer or HttpOnly-cookie JWT tokens on incoming HTTP requests,
 * enforcing live user activation and email authorization checks.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final BaseUserRepository baseUserRepository;
    private final AuthorizedEmailRepository authorizedEmailRepository;

    public JwtAuthenticationFilter(
            JwtTokenProvider jwtTokenProvider,
            BaseUserRepository baseUserRepository,
            AuthorizedEmailRepository authorizedEmailRepository
    ) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.baseUserRepository = baseUserRepository;
        this.authorizedEmailRepository = authorizedEmailRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String token = extractToken(request);
        if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)) {
            UUID userId = jwtTokenProvider.getUserId(token);
            String email = jwtTokenProvider.getEmail(token);
            UserRole role = jwtTokenProvider.getRole(token);

            if (role != null && role.isAcademicDemoRole()) {
                BaseUser user = baseUserRepository.findById(userId).orElse(null);
                boolean emailRevoked = email != null && authorizedEmailRepository.findByEmailIgnoreCase(email)
                        .map(auth -> !auth.isActive())
                        .orElse(false);

                if (user != null && user.isActiveForLogin() && !emailRevoked) {
                    AuthenticatedUser principal = new AuthenticatedUser(userId, user.getEmail(), "", user.getRole(), true);
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7).trim();
        }
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("diu_jwt".equals(cookie.getName()) && StringUtils.hasText(cookie.getValue())) {
                    return cookie.getValue().trim();
                }
            }
        }
        return null;
    }
}
