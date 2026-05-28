
package com.pideycome.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.pideycome.backend.enums.EstadoOrden;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orden")
@Data
public class Orden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String mesa;
    private String cliente;
    private String tipo;

    @Enumerated(EnumType.STRING)
    private EstadoOrden estado;

    @ManyToOne
    private Usuario mesero;

    private Double total;

    private LocalDateTime fecha;

    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemOrden> items;

}
