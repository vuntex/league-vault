package com.leaguevault.application.handler.auth;

import com.leaguevault.application.bus.CommandHandler;
import com.leaguevault.application.command.auth.*;
import com.leaguevault.domain.model.User;
import com.leaguevault.domain.repository.UserRepository;
import com.leaguevault.infrastructure.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class RegisterCommandHandler implements CommandHandler<RegisterCommand, AuthResult> {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResult handle(RegisterCommand cmd) {
        if (userRepository.existsByUsername(cmd.username())) {
            throw new IllegalArgumentException(
                    "Benutzername bereits vergeben: " + cmd.username()
            );
        }
        if (userRepository.existsByEmail(cmd.email())) {
            throw new IllegalArgumentException(
                    "E-Mail bereits registriert: " + cmd.email()
            );
        }

        User user = User.builder()
                .username(cmd.username())
                .email(cmd.email())
                .passwordHash(passwordEncoder.encode(cmd.rawPassword()))
                .build();

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved.getId(), saved.getUsername());

        log.info("Registered new user: {}", saved.getUsername());
        return new AuthResult(token, saved.getUsername(), saved.getId());
    }
}
