
package com.pideycome.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.pideycome.backend.repository.UsuarioRepository;
import com.pideycome.backend.entity.Usuario;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repo;
    private final BCryptPasswordEncoder passwordEncoder; // ✅ NUEVO

    public List<Usuario> listar() {
        return repo.findAll();
    }

    public Usuario guardar(Usuario u) {

        // ✅ LIMPIAR ESPACIOS DEL USERNAME
        if (u.getUsername() != null) {
            u.setUsername(u.getUsername().trim().toLowerCase());
        }

        if (u.getUsername() != null && repo.findByUsername(u.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un usuario con ese username");
        }

        // ✅ ENCRIPTAR PASSWORD SOLO SI ES NUEVO O CAMBIÓ
        if (u.getPassword() != null && !u.getPassword().startsWith("$2a$")) {
            u.setPassword(passwordEncoder.encode(u.getPassword()));
        }

        return repo.save(u);
    }

    public void eliminar(Long id, String usuarioActual) {
        Usuario usuario = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getUsername().equalsIgnoreCase(usuarioActual)) {
            throw new IllegalArgumentException("No puedes eliminar el usuario con el que tienes la sesion iniciada");
        }

        repo.delete(usuario);
    }
}
