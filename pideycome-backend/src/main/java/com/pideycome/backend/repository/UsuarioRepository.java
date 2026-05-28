package com.pideycome.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pideycome.backend.entity.Usuario;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
}

