package com.leaguevault.application.handler.auth;

import com.leaguevault.application.bus.CommandHandler;
import com.leaguevault.application.command.auth.*;
import com.leaguevault.domain.model.User;
import com.leaguevault.domain.repository.UserRepository;
import com.leaguevault.infrastructure.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoginCommandHandler
        implements CommandHandler<LoginCommand, AuthResult> {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public AuthResult handle(LoginCommand cmd) {
        User user = userRepository.findByUsername(cmd.username())
                .orElseThrow(() -> new BadCredentialsException(
                        "Ungültige Anmeldedaten"
                ));

        if (!passwordEncoder.matches(cmd.rawPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Ungültige Anmeldedaten");
        }

        String token = jwtService.generateToken(user.getId(), user.getUsername());

        log.info("User logged in: {}", user.getUsername());
        return new AuthResult(token, user.getUsername(), user.getId());
    }
}
