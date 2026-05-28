
package com.pideycome.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import com.pideycome.backend.enums.EstadoFactura;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
@Entity
public class Factura {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "El cliente es obligatorio")
    @Size(max = 80, message = "El cliente no puede superar 80 caracteres")
    private String cliente;

    @Size(max = 20, message = "La mesa no puede superar 20 caracteres")
    private String mesa;

    @NotBlank(message = "El tipo es obligatorio")
    @Pattern(regexp = "LOCAL|LLEVAR|DELIVERY", message = "El tipo debe ser LOCAL, LLEVAR o DELIVERY")
    private String tipo;

    @NotNull(message = "El total es obligatorio")
    @DecimalMin(value = "0.0", inclusive = true, message = "Total inválido")
    private Double total;

    @Enumerated(EnumType.STRING)
    private EstadoFactura estado;

    private LocalDateTime fecha;

    private String mesero;

    private String cajero;

    @NotNull(message = "Debe tener items")
    @Size(min = 1, message = "Debe tener al menos un producto")
    @Valid
    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FacturaItem> items;

}
