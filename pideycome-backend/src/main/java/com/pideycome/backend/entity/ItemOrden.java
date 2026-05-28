package com.pideycome.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "item_orden")
@Data
public class ItemOrden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "producto_id")
    private Producto producto;

    private Integer cantidad;

    @ManyToOne
    @JoinColumn(name = "orden_id")
    @JsonIgnore // 🔥 ESTO ES LO MÁS IMPORTANTE (EVITA LOOP)
    private Orden orden;
}


