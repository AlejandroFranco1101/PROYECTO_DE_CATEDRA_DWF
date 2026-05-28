package com.pideycome.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.pideycome.backend.entity.Producto;
import com.pideycome.backend.service.ProductoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@CrossOrigin
@Validated
public class ProductoController {

    private final ProductoService service;

    // ✅ LISTAR
    @GetMapping
    public List<Producto> listar() {
        return service.listar();
    }

    // ✅ CREAR
    @PostMapping
    public Producto guardar(@Valid @RequestBody Producto p) {
        return service.guardar(p);
    }

    // ✅ ACTUALIZAR (CORRECTO CON SERVICE)
    @PutMapping("/{id}")
    public Producto actualizar(@Positive(message = "El id debe ser mayor que 0") @PathVariable Long id,
                               @Valid @RequestBody Producto producto) {

        Producto existente = service.obtenerPorId(id);

        existente.setNombre(producto.getNombre());
        existente.setPrecio(producto.getPrecio());
        existente.setStock(producto.getStock());

        return service.guardar(existente);
    }

    // ✅ ELIMINAR (CORRECTO CON SERVICE)
    @DeleteMapping("/{id}")
    public void eliminar(@Positive(message = "El id debe ser mayor que 0") @PathVariable Long id) {
        service.eliminar(id);
    }
}

