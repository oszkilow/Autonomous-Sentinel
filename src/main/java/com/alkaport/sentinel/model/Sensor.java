package com.alkaport.sentinel.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Table(name = "sensores", indexes = {
    @Index(name = "idx_sensor_ubicacion", columnList = "ubicacion"),
    @Index(name = "idx_sensor_tipo", columnList = "tipo"),
    @Index(name = "idx_sensor_estado", columnList = "estado")
})
public class Sensor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 50)
    private String tipo;

    @Column(length = 100)
    private String ubicacion;

    private Double valor;

    @Column(length = 20)
    private String unidad;

    @Column(length = 20)
    private String estado;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "valor_minimo")
    private Double valorMinimo;

    @Column(name = "valor_maximo")
    private Double valorMaximo;

    @Column(name = "frecuencia_lectura_segundos")
    private Integer frecuenciaLecturaSegundos;

    @Column(name = "activo")
    @Builder.Default
    private Boolean activo = true;

    @CreatedDate
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @LastModifiedDate
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @CreatedBy
    @Column(name = "creado_por", length = 50)
    private String creadoPor;

    @LastModifiedBy
    @Column(name = "actualizado_por", length = 50)
    private String actualizadoPor;

    @Version
    private Long version;
}