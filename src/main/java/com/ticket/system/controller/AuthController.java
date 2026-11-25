
package com.ticket.system.controller;

import com.ticket.system.dto.RegisterRequest;
import com.ticket.system.entity.AppUser;
import com.ticket.system.repository.AppUserRepository;
import com.ticket.system.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final AppUserRepository appUserRepository;
    private final AuthenticationManager authenticationManager;

    public AuthController(
            AuthService authService,
            AppUserRepository appUserRepository,
            AuthenticationManager authenticationManager) {

        this.authService = authService;
        this.appUserRepository = appUserRepository;
        this.authenticationManager = authenticationManager;
    }

    // Register a new customer account
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request) {

        try {
            AppUser user = authService.register(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "message", "Registration successful",
                            "id", user.getId(),
                            "name", user.getFullName(),
                            "email", user.getEmail(),
                            "role", user.getRole()
                    )
            );

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", ex.getMessage())
            );
        }
    }

    // Authenticate user and create a session
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        if (request.email() == null || request.email().isBlank()
                || request.password() == null
                || request.password().isBlank()) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", "Email and password are required")
            );
        }

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    request.password()
                            )
                    );

            // Create a session and rotate its ID after login.
            HttpSession session = httpRequest.getSession(true);
            httpRequest.changeSessionId();

            // Save the authenticated security context in the session.
            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            session.setAttribute(
                    HttpSessionSecurityContextRepository
                            .SPRING_SECURITY_CONTEXT_KEY,
                    context
            );

            AppUser user = appUserRepository
                    .findByEmailIgnoreCase(email)
                    .orElseThrow();

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Login successful",
                            "id", user.getId(),
                            "name", user.getFullName(),
                            "email", user.getEmail(),
                            "role", user.getRole()
                    )
            );

        } catch (AuthenticationException ex) {
            SecurityContextHolder.clearContext();

            return ResponseEntity.status(
                    HttpStatus.UNAUTHORIZED
            ).body(
                    Map.of("message", "Invalid email or password")
            );
        }
    }

    // Get the currently authenticated user
    @GetMapping("/me")
    public ResponseEntity<?> currentUser(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            return ResponseEntity.status(
                    HttpStatus.UNAUTHORIZED
            ).body(
                    Map.of("message", "Not authenticated")
            );
        }

        return appUserRepository
                .findByEmailIgnoreCase(authentication.getName())
                .filter(AppUser::isEnabled)
                .<ResponseEntity<?>>map(user ->
                        ResponseEntity.ok(
                                Map.of(
                                        "id", user.getId(),
                                        "name", user.getFullName(),
                                        "email", user.getEmail(),
                                        "role", user.getRole()
                                )
                        ))
                .orElseGet(() ->
                        ResponseEntity.status(
                                HttpStatus.UNAUTHORIZED
                        ).body(
                                Map.of("message", "User account not found")
                        ));
    }

    // Log out and invalidate the current session
    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(
                Map.of("message", "Logout successful")
        );
    }

    // Login request format
    public record LoginRequest(
            String email,
            String password
    ) {
    }
}
