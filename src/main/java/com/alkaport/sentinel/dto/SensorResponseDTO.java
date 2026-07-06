package com.alkaport.sentinel.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorResponseDTO {

    private Long id;
    private String nombre;
    private String tipo;
    private String ubicacion;
    private Double valor;
    private String unidad;
    private String estado;
    private String descripcion;
    private Double valorMinimo;
    private Double valorMaximo;
    private Integer frecuenciaLecturaSegundos;
    private Boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private String creadoPor;
    private String actualizadoPor;
    private Long version;
}
