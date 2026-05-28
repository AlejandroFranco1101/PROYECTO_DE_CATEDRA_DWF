
package com.pideycome.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import com.pideycome.backend.entity.Orden;
import com.pideycome.backend.service.OrdenService;
import com.pideycome.backend.dto.OrdenRequest;
import com.pideycome.backend.enums.EstadoOrden;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.validation.annotation.Validated;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin
@Validated
public class OrdenController {

    private final OrdenService service;

    // ✅ LISTAR
    @GetMapping
    public List<Orden> listar() {
        return service.listar();
    }

    // ✅ CREAR
    @PostMapping
    public Orden crear(@Valid @RequestBody OrdenRequest request) {
        return service.crear(request);
    }

    // ✅ ✅ ✅ 🔥 AQUÍ ESTÁ EL DEBUG IMPORTANTE
    @PutMapping("/{id}")
    public Orden actualizar(@Positive(message = "El id debe ser mayor que 0") @PathVariable Long id,
                            @RequestBody Orden orden) {

        Orden existente = service.obtenerPorId(id);

        if (orden.getEstado() != null) {
            existente.setEstado(orden.getEstado());
        }

        return service.guardar(existente);
    }

    // ✅ ELIMINAR
    @DeleteMapping("/{id}")
    public void eliminar(@Positive(message = "El id debe ser mayor que 0") @PathVariable Long id) {
        service.eliminar(id);
    }

    // ✅ REPORTE
    @GetMapping("/reporte")
    public Map<String, Object> reporte() {
        Map<String, Object> data = new HashMap<>();

        data.put("totalVentas", service.totalVentas());
        data.put("totalOrdenes", service.totalOrdenes());
        data.put("promedio", service.promedioOrden());
        data.putAll(service.reporteDiario());

        return data;
    }

    // ✅ ACTUALIZAR ITEMS
    @PutMapping("/{id}/actualizar-items")
    public Orden actualizarItems(
            @Positive(message = "El id debe ser mayor que 0") @PathVariable Long id,
            @Valid @RequestBody OrdenRequest request
    ) {
        return service.actualizarItems(id, request);
    }

    // ✅ MANDAR A CAJA (no lo usamos aún para debug)
    @PutMapping("/{id}/caja")
    public void mandarACaja(@Positive(message = "El id debe ser mayor que 0") @PathVariable Long id) {
        service.mandarACaja(id);
    }

}
