package com.stockpilot.backend.service;


import com.stockpilot.backend.dto.AuthResponse;
import com.stockpilot.backend.dto.LoginRequest;
import com.stockpilot.backend.dto.RegisterRequest;
import com.stockpilot.backend.dto.RegisterResponse;
import com.stockpilot.backend.entity.AppUser;
import com.stockpilot.backend.entity.Role;
import com.stockpilot.backend.exception.DuplicateEmailException;
import com.stockpilot.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JWTService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {
        String normalizedEmail = request.email()
                .trim().toLowerCase();

        if(userRepository.existsByEmailIgnoreCase(normalizedEmail)){
            throw new DuplicateEmailException(
                    "An account with this email already exists"
            );
        }

        String encodedPassword = passwordEncoder.encode(request.password());

        AppUser appUser = new AppUser(
                request.name().trim(),
                normalizedEmail,
                encodedPassword,
                Role.STAFF
        );

        AppUser savedUser = userRepository.save(appUser);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                "Registration successful"
        );
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        String normlizedEmail = request.email().trim().toLowerCase();

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(normlizedEmail,request.password()));

        AppUser appUser = userRepository.findByEmailIgnoreCase(normlizedEmail)
                .orElseThrow();

        String token = jwtService.generateToken(
                appUser.getEmail(),
                appUser.getRole().name()
        );

        return new AuthResponse(
                token,
                "Bearer",
                appUser.getId(),
                appUser.getName(),
                appUser.getEmail(),
                appUser.getRole().name()
        );
    }
}
