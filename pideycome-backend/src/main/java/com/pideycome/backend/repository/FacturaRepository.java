package com.pideycome.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pideycome.backend.entity.Factura;

import java.time.LocalDateTime;
import java.util.List;

public interface FacturaRepository extends JpaRepository<Factura, Long> {
    List<Factura> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
}
