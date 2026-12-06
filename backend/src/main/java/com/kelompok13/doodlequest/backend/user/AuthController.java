package com.kelompok13.doodlequest.backend.user;

import com.kelompok13.doodlequest.backend.security.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;
    private final RateLimitService rateLimit;

    public AuthController(
            AuthService auth,
            RateLimitService rateLimit) {
        this.auth = auth;
        this.rateLimit = rateLimit;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(
            @Valid @RequestBody AuthRequest request,
            HttpServletRequest httpRequest) {

        rateLimit.checkLimit(
                "register:" + httpRequest.getRemoteAddr(), 3);

        return auth.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody AuthRequest request,
            HttpServletRequest httpRequest) {

        rateLimit.checkLimit(
                "login:" + httpRequest.getRemoteAddr(), 5);

        return auth.login(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            @RequestHeader(
                    value = "Authorization",
                    required = false) String authorization) {

        auth.logout(authorization);
    }
}