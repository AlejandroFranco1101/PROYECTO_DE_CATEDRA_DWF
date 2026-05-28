
package com.pideycome.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.pideycome.backend.entity.Usuario;
import com.pideycome.backend.service.UsuarioService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/usuarios") // ✅ CAMBIO AQUÍ (ANTES ERA /api/users)
@RequiredArgsConstructor
@CrossOrigin
@Validated
public class UsuarioController {

    private final UsuarioService service;

    // ✅ LISTAR USUARIOS
    @GetMapping
    public List<Usuario> listar() {
        return service.listar();
    }

    // ✅ CREAR USUARIO
    @PostMapping
    public Usuario guardar(@Valid @RequestBody Usuario u) {
        return service.guardar(u);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@Positive(message = "El id debe ser mayor que 0") @PathVariable Long id,
                         Authentication authentication) {
        service.eliminar(id, authentication.getName());
    }
}
