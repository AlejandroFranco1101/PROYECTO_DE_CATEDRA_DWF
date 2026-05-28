
package com.pideycome.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Data // ✅ 🔥 ESTE ES EL FIX
@Entity
public class FacturaItem {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank(message = "El producto es obligatorio")
    @Size(max = 80, message = "El producto no puede superar 80 caracteres")
    private String producto;

    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private int cantidad;

    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que 0")
    private double precio;

    @ManyToOne
    @JsonIgnore
    private Factura factura;
}
