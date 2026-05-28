
package com.pideycome.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pideycome.backend.entity.*;
import com.pideycome.backend.repository.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FacturaService {

    private final FacturaRepository facturaRepo;
    private final OrdenRepository ordenRepo;

    // ✅ CREAR FACTURA DESDE ORDEN
    public Factura crearDesdeOrden(Long ordenId) {

        Orden orden = ordenRepo.findById(ordenId).orElseThrow();

        Factura factura = new Factura();

        factura.setCliente(orden.getCliente());
        factura.setMesa(orden.getMesa());
        factura.setTipo(orden.getTipo());

        // ✅ FECHA Y HORA
        factura.setFecha(LocalDateTime.now());

        // ✅ ESTADO INICIAL (pendiente)
        factura.setEstado(null);

        // ✅ ✅ NUEVO → MESERO
        if (orden.getMesero() != null) {
            factura.setMesero(orden.getMesero().getUsername());
        } else {
            factura.setMesero("Sistema");
        }

        // ✅ CAJERO AÚN NO (todavía no se cobra)
        factura.setCajero(null);

        List<FacturaItem> items = new ArrayList<>();

        for (ItemOrden item : orden.getItems()) {

            FacturaItem fi = new FacturaItem();

            fi.setProducto(item.getProducto().getNombre());
            fi.setCantidad(item.getCantidad());
            fi.setPrecio(item.getProducto().getPrecio());

            fi.setFactura(factura);

            items.add(fi);
        }

        factura.setItems(items);
        factura.setTotal(orden.getTotal());

        return facturaRepo.save(factura);
    }

    // ✅ LISTAR
    public List<Factura> listar() {
        return facturaRepo.findAll();
    }

    // ✅ OBTENER
    public Factura obtenerPorId(Long id) {
        return facturaRepo.findById(id).orElseThrow();
    }

    // ✅ GUARDAR
    @Transactional
    public Factura guardar(Factura factura) {
        return facturaRepo.save(factura);
    }

}
