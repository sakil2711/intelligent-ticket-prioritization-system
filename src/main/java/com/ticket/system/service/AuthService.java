
package com.ticket.system.service;

import com.ticket.system.dto.RegisterRequest;
import com.ticket.system.entity.AppUser;
import com.ticket.system.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser register(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (appUserRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists."
            );
        }

        AppUser user = new AppUser();
        user.setFullName(request.getName().trim());
        user.setEmail(email);

        // Never store a plain-text password.
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // Public registration creates customer accounts only.
        user.setRole("CUSTOMER");
        user.setEnabled(true);

        return appUserRepository.save(user);
    }
}
