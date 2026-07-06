package com.alkaport.sentinel.repository;

import com.alkaport.sentinel.model.Sensor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SensorRepository extends JpaRepository<Sensor, Long> {

    // Consultas básicas por campos
    Optional<Sensor> findByNombre(String nombre);
    List<Sensor> findByTipo(String tipo);
    List<Sensor> findByUbicacion(String ubicacion);
    List<Sensor> findByEstado(String estado);
    List<Sensor> findByActivoTrue();
    List<Sensor> findByActivoFalse();

    // Consultas combinadas
    List<Sensor> findByTipoAndUbicacion(String tipo, String ubicacion);
    List<Sensor> findByTipoAndEstado(String tipo, String estado);

    // Consultas con LIKE para búsqueda parcial
    List<Sensor> findByNombreContainingIgnoreCase(String nombre);
    List<Sensor> findByUbicacionContainingIgnoreCase(String ubicacion);

    // Consultas con rangos de valores
    List<Sensor> findByValorBetween(Double min, Double max);

    // Consultas con fechas
    List<Sensor> findByFechaCreacionAfter(LocalDateTime fecha);
    List<Sensor> findByFechaCreacionBetween(LocalDateTime inicio, LocalDateTime fin);

    // Consultas con paginación
    Page<Sensor> findByTipo(String tipo, Pageable pageable);
    Page<Sensor> findByUbicacion(String ubicacion, Pageable pageable);
    Page<Sensor> findByEstado(String estado, Pageable pageable);
    Page<Sensor> findByActivoTrue(Pageable pageable);

    // Consultas personalizadas con @Query
    @Query("SELECT s FROM Sensor s WHERE s.valor BETWEEN :min AND :max AND s.activo = true")
    List<Sensor> findActiveSensorsWithValueRange(@Param("min") Double min, @Param("max") Double max);

    @Query("SELECT s FROM Sensor s WHERE s.tipo = :tipo AND s.estado = :estado ORDER BY s.valor DESC")
    List<Sensor> findByTipoAndEstadoOrderByValorDesc(@Param("tipo") String tipo, @Param("estado") String estado);

    @Query("SELECT COUNT(s) FROM Sensor s WHERE s.activo = true")
    Long countActiveSensors();

    @Query("SELECT s FROM Sensor s WHERE s.nombre LIKE %:keyword% OR s.ubicacion LIKE %:keyword% OR s.descripcion LIKE %:keyword%")
    List<Sensor> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT s FROM Sensor s WHERE s.valor < s.valorMinimo OR s.valor > s.valorMaximo")
    List<Sensor> findSensorsOutOfRange();

    // Consulta para sensores que necesitan lectura según frecuencia
    @Query("SELECT s FROM Sensor s WHERE s.activo = true AND " +
           "(s.fechaActualizacion IS NULL OR " +
           "s.fechaActualizacion < :threshold)")
    List<Sensor> findSensorsNeedingReading(@Param("threshold") LocalDateTime threshold);
}