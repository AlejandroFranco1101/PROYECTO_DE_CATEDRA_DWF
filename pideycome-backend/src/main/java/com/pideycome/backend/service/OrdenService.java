
package com.pideycome.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // ✅ 🔥 IMPORTANTE

import com.pideycome.backend.repository.OrdenRepository;
import com.pideycome.backend.repository.ProductoRepository;
import com.pideycome.backend.repository.FacturaRepository;
import com.pideycome.backend.entity.Orden;
import com.pideycome.backend.entity.Producto;
import com.pideycome.backend.entity.ItemOrden;
import com.pideycome.backend.entity.Factura;
import com.pideycome.backend.enums.EstadoOrden;
import com.pideycome.backend.enums.EstadoFactura;
import com.pideycome.backend.dto.OrdenRequest;

import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrdenService {

    private final OrdenRepository repo;
    private final ProductoRepository productoRepo;
    private final FacturaRepository facturaRepo;
    private final SimpMessagingTemplate messagingTemplate;

    // ✅ CREAR ORDEN
    public Orden crear(OrdenRequest request) {

        Orden orden = new Orden();
        orden.setMesa(request.getMesa());
        orden.setCliente(request.getCliente());
        orden.setTipo(request.getTipo());
        orden.setEstado(EstadoOrden.ORDENADA);
        orden.setFecha(LocalDateTime.now());

        double total = 0;
        List<ItemOrden> items = new ArrayList<>();

        for (OrdenRequest.ItemRequest itemReq : request.getItems()) {

            Producto producto = productoRepo.findById(itemReq.getProductoId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            if (producto.getStock() < itemReq.getCantidad()) {
                throw new RuntimeException(
                        "Stock insuficiente para " + producto.getNombre()
                );
            }

            producto.setStock(producto.getStock() - itemReq.getCantidad());
            productoRepo.save(producto);

            ItemOrden item = new ItemOrden();
            item.setProducto(producto);
            item.setCantidad(itemReq.getCantidad());
            item.setOrden(orden);

            total += producto.getPrecio() * itemReq.getCantidad();
            items.add(item);
        }

        orden.setItems(items);
        orden.setTotal(total);

        Orden guardada = repo.save(orden);
        notificarCambio();
        return guardada;
    }

    // ✅ ACTUALIZAR ITEMS
    public Orden actualizarItems(Long orderId, OrdenRequest request) {

        Orden orden = repo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));

        // devolver stock
        for (ItemOrden item : orden.getItems()) {
            Producto producto = item.getProducto();
            producto.setStock(producto.getStock() + item.getCantidad());
            productoRepo.save(producto);
        }

        orden.getItems().clear();

        double total = 0;

        for (OrdenRequest.ItemRequest itemReq : request.getItems()) {

            Producto producto = productoRepo.findById(itemReq.getProductoId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            if (producto.getStock() < itemReq.getCantidad()) {
                throw new RuntimeException(
                        "Stock insuficiente para " + producto.getNombre()
                );
            }

            producto.setStock(producto.getStock() - itemReq.getCantidad());
            productoRepo.save(producto);

            ItemOrden item = new ItemOrden();
            item.setProducto(producto);
            item.setCantidad(itemReq.getCantidad());
            item.setOrden(orden);

            total += producto.getPrecio() * itemReq.getCantidad();

            orden.getItems().add(item);
        }

        orden.setTotal(total);

        Orden guardada = repo.save(orden);
        notificarCambio();
        return guardada;
    }

    // ✅ LISTAR
    public List<Orden> listar() {
        return repo.findAll();
    }

    // ✅ OBTENER
    public Orden obtenerPorId(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));
    }

    // ✅ GUARDAR
    public Orden guardar(Orden orden) {
        Orden guardada = repo.save(orden);
        notificarCambio();
        return guardada;
    }

    // ✅ ELIMINAR
    public void eliminar(Long id) {
        repo.deleteById(id);
        notificarCambio();
    }

    // ✅ REPORTES
    public Double totalVentas() {
        return repo.findAll()
                .stream()
                .mapToDouble(o -> o.getTotal() != null ? o.getTotal() : 0)
                .sum();
    }

    public Long totalOrdenes() {
        return repo.count();
    }

    public Double promedioOrden() {
        List<Orden> ordenes = repo.findAll();

        if (ordenes.isEmpty()) return 0.0;

        double total = ordenes.stream()
                .mapToDouble(o -> o.getTotal() != null ? o.getTotal() : 0)
                .sum();

        return total / ordenes.size();
    }

    public Map<String, Object> reporteDiario() {
        LocalDate hoy = LocalDate.now();
        LocalDateTime inicio = hoy.atStartOfDay();
        LocalDateTime fin = hoy.plusDays(1).atStartOfDay();

        List<Orden> ordenesDia = repo.findByFechaBetween(inicio, fin);
        List<Factura> facturasDia = facturaRepo.findByFechaBetween(inicio, fin);

        double totalVendidoDia = facturasDia.stream()
                .filter(f -> f.getEstado() == EstadoFactura.COBRADA)
                .mapToDouble(f -> f.getTotal() != null ? f.getTotal() : 0)
                .sum();

        return Map.of(
                "totalOrdenesDia", ordenesDia.size() + facturasDia.size(),
                "totalVendidoDia", totalVendidoDia
        );
    }



    public void mandarACaja(Long id) {

        Orden orden = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada"));

        orden.setEstado(EstadoOrden.COBRADA);

        orden.setItems(orden.getItems()); // ✅ ESTE ES EL FIX

        repo.save(orden);
        notificarCambio();
    }

    private void notificarCambio() {
        messagingTemplate.convertAndSend("/topic/orders", "updated");
    }



}
