
package com.pideycome.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import com.pideycome.backend.entity.Factura;
import com.pideycome.backend.service.FacturaService;
import com.pideycome.backend.enums.EstadoFactura;

import java.util.List;

import org.springframework.validation.annotation.Validated;

@RestController
@RequestMapping("/api/facturas")
@RequiredArgsConstructor
@CrossOrigin
@Validated
public class FacturaController {

    private final FacturaService service;

    // ✅ CREAR FACTURA DESDE ORDEN
    @PostMapping("/desde-orden/{id}")
    public Factura crearDesdeOrden(@Positive(message = "El id debe ser mayor que 0") @PathVariable Long id) {
        return service.crearDesdeOrden(id);
    }

    // ✅ LISTAR TODAS
    @GetMapping
    public List<Factura> listar() {
        return service.listar();
    }

    // ✅ ACTUALIZAR (EDITAR ITEMS DESDE CAJA)
    @PutMapping("/{id}")
    public Factura actualizar(
            @Positive(message = "El id debe ser mayor que 0") @PathVariable Long id,
            @Valid @RequestBody Factura factura // ✅ VALIDATION AQUÍ
    ) {

        Factura existente = service.obtenerPorId(id);

        // ✅ actualizar items y total
        factura.getItems().forEach(item -> item.setFactura(existente));
        existente.getItems().clear();
        existente.getItems().addAll(factura.getItems());
        existente.setTotal(factura.getTotal());

        return service.guardar(existente);
    }

    // ✅ CAMBIAR ESTADO (COBRAR / ANULAR)
    @PutMapping("/{id}/estado")
    public Factura cambiarEstado(
            @Positive(message = "El id debe ser mayor que 0") @PathVariable Long id,
            @Pattern(regexp = "COBRADA|ANULADA", message = "El estado debe ser COBRADA o ANULADA") @RequestParam String estado
    ) {

        Factura factura = service.obtenerPorId(id);

        EstadoFactura nuevoEstado = EstadoFactura.valueOf(estado);

        factura.setEstado(nuevoEstado);

        // ✅ GUARDAR CAJERO AL COBRAR
        if (nuevoEstado == EstadoFactura.COBRADA) {
            factura.setCajero("Caja");
        }

        // ✅ OPCIONAL: marcar anulación
        if (nuevoEstado == EstadoFactura.ANULADA) {
            factura.setCajero("Anulada");
        }

        return service.guardar(factura);
    }
}
