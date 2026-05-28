package com.pideycome.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.pideycome.backend.repository.ProductoRepository;
import com.pideycome.backend.entity.Producto;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository repo;

    // ✅ LISTAR
    public List<Producto> listar() {
        return repo.findAll();
    }

    // ✅ CREAR / ACTUALIZAR
    public Producto guardar(Producto p) {
        return repo.save(p);
    }

    // ✅ OBTENER POR ID (NECESARIO PARA EDITAR)
    public Producto obtenerPorId(Long id) {
        return repo.findById(id).orElseThrow();
    }

    // ✅ ELIMINAR
    public void eliminar(Long id) {
        repo.deleteById(id);
    }
}
