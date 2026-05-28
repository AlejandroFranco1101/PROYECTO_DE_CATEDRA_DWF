package com.pideycome.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.pideycome.backend.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {}
