
package com.pideycome.backend.controller;

import com.pideycome.backend.dto.LoginRequest;
import com.pideycome.backend.entity.Usuario;
import com.pideycome.backend.repository.UsuarioRepository;
import com.pideycome.backend.security.JwtUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import jakarta.validation.Valid;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin
public class AuthController {

    private final UsuarioRepository repo;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest user) {

        // ✅ buscar usuario
        Usuario usuario = repo.findByUsername(user.getUsername().trim().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // ✅ validar password encriptado
        if (!passwordEncoder.matches(user.getPassword(), usuario.getPassword())) {
            throw new RuntimeException("Credenciales incorrectas");
        }

        // ✅ ✅ ✅ NUEVO: OBTENER ROL
        String rol = usuario.getRol().name(); // ADMIN o CAJERO

        // ✅ ✅ ✅ GENERAR TOKEN CON ROL
        String token = jwtUtil.generarToken(usuario.getUsername(), rol);

        Map<String, String> response = new HashMap<>();
        response.put("token", token);

        return response;
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        response.put("username", authentication.getName());
        response.put("authorities", authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList());
        return response;
    }
}
