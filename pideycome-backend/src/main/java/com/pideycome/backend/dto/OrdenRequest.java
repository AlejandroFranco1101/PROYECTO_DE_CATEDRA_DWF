package com.pideycome.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class OrdenRequest {

    @NotBlank(message = "La mesa es obligatoria")
    @Size(max = 20, message = "La mesa no puede superar 20 caracteres")
    private String mesa;

    @NotBlank(message = "El cliente es obligatorio")
    @Size(max = 80, message = "El cliente no puede superar 80 caracteres")
    private String cliente;

    @NotBlank(message = "El tipo es obligatorio")
    @Pattern(regexp = "LOCAL|LLEVAR|DELIVERY", message = "El tipo debe ser LOCAL, LLEVAR o DELIVERY")
    private String tipo;

    @NotNull(message = "Debe enviar items")
    @Size(min = 1, message = "Debe enviar al menos un item")
    @Valid
    private List<ItemRequest> items;

    @Data
    public static class ItemRequest {
        @NotNull(message = "El productoId es obligatorio")
        @Positive(message = "El productoId debe ser mayor que 0")
        private Long productoId;

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        private Integer cantidad;
    }
}
