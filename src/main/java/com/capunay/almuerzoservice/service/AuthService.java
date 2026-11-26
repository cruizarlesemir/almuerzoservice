package com.capunay.almuerzoservice.service;

import com.capunay.almuerzoservice.dto.AuthResponse;
import com.capunay.almuerzoservice.dto.LoginRequest;
import com.capunay.almuerzoservice.dto.RegisterRequest;
import com.capunay.almuerzoservice.entity.Rol;
import com.capunay.almuerzoservice.entity.Usuario;
import com.capunay.almuerzoservice.repository.UsuarioRepository;
import com.capunay.almuerzoservice.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de autenticación para registro e inicio de sesión con JWT.
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("El email ya está registrado: " + email);
        }

        Usuario usuario = new Usuario(
                request.nombre().trim(),
                email,
                passwordEncoder.encode(request.password()),
                request.rol() != null ? request.rol() : Rol.USER
        );

        Usuario guardado = usuarioRepository.save(usuario);
        String token = jwtService.generateToken(guardado);
        return new AuthResponse(token, guardado.getEmail(), guardado.getNombre(), guardado.getRol().name());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
        );

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + email));

        String token = jwtService.generateToken(usuario);
        return new AuthResponse(token, usuario.getEmail(), usuario.getNombre(), usuario.getRol().name());
    }
}
