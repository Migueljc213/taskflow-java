package com.taskflow.service;

import com.taskflow.domain.entity.User;
import com.taskflow.domain.repository.UserRepository;
import com.taskflow.dto.request.LoginRequest;
import com.taskflow.dto.request.RegisterRequest;
import com.taskflow.dto.response.AuthResponse;
import com.taskflow.exception.BusinessException;
import com.taskflow.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// @Service: bean gerenciado pelo Spring (componente de negócio)
// @Transactional: garante atomicidade nas operações de banco
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Validações de negócio separadas da validação de formato
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username '" + request.getUsername() + "' já está em uso");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email '" + request.getEmail() + "' já está cadastrado");
        }

        // Builder pattern para criação de entidade
        var user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))  // Hash da senha
                .fullName(request.getFullName())
                .build();

        var savedUser = userRepository.save(user);
        log.info("Novo usuário registrado: {}", savedUser.getUsername());

        var token = jwtService.generateToken(savedUser);
        return AuthResponse.of(token, savedUser.getUsername(), savedUser.getEmail(),
                savedUser.getFullName(), savedUser.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        // AuthenticationManager delega para o provider configurado no SecurityConfig
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("Usuário não encontrado"));

        var token = jwtService.generateToken(user);
        log.info("Login realizado: {}", user.getUsername());
        return AuthResponse.of(token, user.getUsername(), user.getEmail(),
                user.getFullName(), user.getRole().name());
    }
}
