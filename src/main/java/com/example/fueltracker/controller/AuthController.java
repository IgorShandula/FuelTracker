package com.example.fueltracker.controller;

import com.example.fueltracker.config.*;
import com.example.fueltracker.dto.*;
import com.example.fueltracker.service.*;
import jakarta.servlet.http.*;
import lombok.*;
import lombok.extern.slf4j.*;
import org.apache.catalina.filters.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.validation.annotation.*;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final TokenService tokenService;
    private final AuthenticationService authenticationService;
    private final SignupRateLimiter rateLimiter;

    @Value("${app.auth.cookieName:SESSION}")
    private String cookieName;

    @Value("${app.auth.cookieSecure:true}")
    private boolean cookieSecure;

    @Value("${app.auth.cookieSameSite:None}")
    private String cookieSameSite;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Validated @RequestBody SignupRequest req, HttpServletRequest request) {
        log.debug("Signup request received: {}", req);
        try {
            String ip = extractClientIp(request);
            log.debug("Client ip: {}", ip);
        if (!rateLimiter.tryConsume(ip)) {
            log.debug("Rate limit exceeded for IP: {}", ip);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Too many signup attempts");
        }

        authenticationService.signup(req);
        } catch (Exception e) {
            log.error("Error during signup for user: {}", req.getEmail(), e);
            throw new RuntimeException(e);

        }
        log.info("User registered successfully: {}", req.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    private String extractClientIp(HttpServletRequest request) {
        String xfwd = request.getHeader("X-Forwarded-For");
        if (xfwd != null && !xfwd.isBlank()) {
            // may be comma separated; take the first real client IP
            return xfwd.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpServletResponse response) {
        var authenticatedUser = authenticationService.authenticate(req);
        String token = tokenService.generateToken(authenticatedUser);

        ResponseCookie cookie = ResponseCookie.from(cookieName, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .sameSite(cookieSameSite)
                .maxAge(60 * 60 * 4)
                .build();

        response.addHeader("Set-Cookie", cookie.toString());

        // Return user info (but not the token or password, using httponly cookies) to the frontend
        var userResponse = new UserResponse(
                authenticatedUser.getId(),
                authenticatedUser.getDisplayName(),
                authenticatedUser.getEmail()
        );
        return ResponseEntity.ok(userResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@CookieValue(name = "${app.auth.cookieName:SESSION}", required = false) String token,
                                    HttpServletResponse response) {
        // TODO: revoke token in persistent store if implemented
        ResponseCookie cleared = ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .sameSite(cookieSameSite)
                .maxAge(0)
                .build();
        response.addHeader("Set-Cookie", cleared.toString());
        return ResponseEntity.noContent().build();
    }
}
