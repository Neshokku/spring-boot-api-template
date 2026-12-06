package com.template.api.iam.application.internal.commandservices;

import java.util.Locale;
import java.util.Optional;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.template.api.iam.domain.model.aggregates.User;
import com.template.api.iam.domain.model.commands.CreateUserCommand;
import com.template.api.iam.domain.model.commands.SignInCommand;
import com.template.api.iam.domain.model.valueobjects.AuthenticatedUser;
import com.template.api.iam.domain.services.UserCommandService;
import com.template.api.iam.infrastructure.persistence.jpa.repositories.UserRepository;
import com.template.api.shared.infrastructure.security.JwtService;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class UserCommandServiceImpl implements UserCommandService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    UserCommandServiceImpl(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public Optional<User> handle(CreateUserCommand command) {
        var username = command.username().strip().toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsername(username)) {
            return Optional.empty(); // el controlador lo traduce a 409
        }
        var user = User.registerPlayer(username, passwordEncoder.encode(command.password()));
        return Optional.of(userRepository.save(user));
    }

    @Override
    public Optional<AuthenticatedUser> handle(SignInCommand command) {
        var username = command.username().strip().toLowerCase(Locale.ROOT);

        // Lanza BadCredentialsException si usuario/clave son incorrectos o el usuario está inactivo
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, command.password()));

        return userRepository.findByUsername(username)
                .map(user -> new AuthenticatedUser(user, jwtService.generateToken(user.getUsername())));
    }
    
}
