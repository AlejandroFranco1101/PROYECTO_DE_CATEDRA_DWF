
package com.pideycome.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pideycome.backend.entity.Orden;

import java.time.LocalDateTime;
import java.util.List;

public interface OrdenRepository extends JpaRepository<Orden, Long> {
    List<Orden> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
}
