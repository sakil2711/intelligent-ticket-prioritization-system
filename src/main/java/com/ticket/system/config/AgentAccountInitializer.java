package com.ticket.system.config;

import com.ticket.system.entity.AppUser;
import com.ticket.system.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AgentAccountInitializer {

    @Bean
    CommandLineRunner createInitialAgent(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            // Optional initial agent. Configure these environment variables locally.
            // No default password or personal email is committed to source control.
            String name = System.getenv("INITIAL_AGENT_NAME");
            String email = System.getenv("INITIAL_AGENT_EMAIL");
            String password = System.getenv("INITIAL_AGENT_PASSWORD");

            if (isBlank(name) || isBlank(email) || isBlank(password)) {
                System.out.println("Initial agent not configured; skipping seed.");
                return;
            }

            if (appUserRepository.existsByEmailIgnoreCase(email)) {
                System.out.println("Initial agent already exists.");
                return;
            }

            AppUser agent = new AppUser();
            agent.setFullName(name);
            agent.setEmail(email.toLowerCase());
            agent.setPasswordHash(passwordEncoder.encode(password));
            agent.setRole("AGENT");
            agent.setEnabled(true);
            appUserRepository.save(agent);

            System.out.println("Initial agent account created.");
        };
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
