package com.alkaport.sentinel.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String nombre;

    @Size(max = 50, message = "El tipo no puede exceder 50 caracteres")
    private String tipo;

    @Size(max = 100, message = "La ubicación no puede exceder 100 caracteres")
    private String ubicacion;

    @DecimalMin(value = "-999999.999", message = "El valor mínimo es -999999.999")
    @DecimalMax(value = "999999.999", message = "El valor máximo es 999999.999")
    private Double valor;

    @Size(max = 20, message = "La unidad no puede exceder 20 caracteres")
    private String unidad;

    @Size(max = 20, message = "El estado no puede exceder 20 caracteres")
    private String estado;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String descripcion;

    @DecimalMin(value = "-999999.999", message = "El valor mínimo es -999999.999")
    private Double valorMinimo;

    @DecimalMax(value = "999999.999", message = "El valor máximo es 999999.999")
    private Double valorMaximo;

    @Min(value = 1, message = "La frecuencia mínima es 1 segundo")
    @Max(value = 86400, message = "La frecuencia máxima es 86400 segundos (24 horas)")
    private Integer frecuenciaLecturaSegundos;

    private Boolean activo;
}
