package com.pideycome.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "movimiento")
@Data
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipo;
    private Integer cantidad;

    @ManyToOne
    private Producto producto;
}

