package com.alkaport.sentinel.service;

import com.alkaport.sentinel.dto.SensorRequestDTO;
import com.alkaport.sentinel.dto.SensorResponseDTO;
import com.alkaport.sentinel.exception.BusinessException;
import com.alkaport.sentinel.exception.ResourceNotFoundException;
import com.alkaport.sentinel.mapper.SensorMapper;
import com.alkaport.sentinel.model.Sensor;
import com.alkaport.sentinel.repository.SensorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SensorService {

    private final SensorRepository sensorRepository;
    private final SensorMapper sensorMapper;

    @Transactional(readOnly = true)
    public List<SensorResponseDTO> findAll() {
        log.info("Obteniendo todos los sensores");
        List<Sensor> sensores = sensorRepository.findAll();
        return sensores.stream()
                .map(sensorMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<SensorResponseDTO> findAll(Pageable pageable) {
        log.info("Obteniendo sensores con paginación: {}", pageable);
        Page<Sensor> sensores = sensorRepository.findAll(pageable);
        return sensores.map(sensorMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public SensorResponseDTO findById(Long id) {
        log.info("Buscando sensor por ID: {}", id);
        Sensor sensor = sensorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor", id));
        return sensorMapper.toResponseDTO(sensor);
    }

    @Transactional(readOnly = true)
    public SensorResponseDTO findByNombre(String nombre) {
        log.info("Buscando sensor por nombre: {}", nombre);
        Sensor sensor = sensorRepository.findByNombre(nombre)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor", "nombre", nombre));
        return sensorMapper.toResponseDTO(sensor);
    }

    @Transactional(readOnly = true)
    public List<SensorResponseDTO> findByTipo(String tipo) {
        log.info("Buscando sensores por tipo: {}", tipo);
        List<Sensor> sensores = sensorRepository.findByTipo(tipo);
        return sensores.stream()
                .map(sensorMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SensorResponseDTO> findByUbicacion(String ubicacion) {
        log.info("Buscando sensores por ubicación: {}", ubicacion);
        List<Sensor> sensores = sensorRepository.findByUbicacion(ubicacion);
        return sensores.stream()
                .map(sensorMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SensorResponseDTO> findByEstado(String estado) {
        log.info("Buscando sensores por estado: {}", estado);
        List<Sensor> sensores = sensorRepository.findByEstado(estado);
        return sensores.stream()
                .map(sensorMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SensorResponseDTO> findActiveSensors() {
        log.info("Buscando sensores activos");
        List<Sensor> sensores = sensorRepository.findByActivoTrue();
        return sensores.stream()
                .map(sensorMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SensorResponseDTO> searchByKeyword(String keyword) {
        log.info("Buscando sensores con keyword: {}", keyword);
        List<Sensor> sensores = sensorRepository.searchByKeyword(keyword);
        return sensores.stream()
                .map(sensorMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SensorResponseDTO> findSensorsWithValueRange(Double min, Double max) {
        log.info("Buscando sensores activos con valor entre {} y {}", min, max);
        List<Sensor> sensores = sensorRepository.findActiveSensorsWithValueRange(min, max);
        return sensores.stream()
                .map(sensorMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SensorResponseDTO> findSensorsOutOfRange() {
        log.info("Buscando sensores fuera de rango");
        List<Sensor> sensores = sensorRepository.findSensorsOutOfRange();
        return sensores.stream()
                .map(sensorMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public SensorResponseDTO create(SensorRequestDTO requestDTO) {
        log.info("Creando nuevo sensor: {}", requestDTO.getNombre());
        
        // Validar que no exista un sensor con el mismo nombre
        sensorRepository.findByNombre(requestDTO.getNombre())
                .ifPresent(existing -> {
                    throw new BusinessException("Ya existe un sensor con el nombre: " + requestDTO.getNombre());
                });

        // Validar rango de valores si están definidos
        validateValueRange(requestDTO);

        Sensor sensor = sensorMapper.toEntity(requestDTO);
        Sensor savedSensor = sensorRepository.save(sensor);
        
        log.info("Sensor creado exitosamente con ID: {}", savedSensor.getId());
        return sensorMapper.toResponseDTO(savedSensor);
    }

    public SensorResponseDTO update(Long id, SensorRequestDTO requestDTO) {
        log.info("Actualizando sensor con ID: {}", id);
        
        Sensor existingSensor = sensorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor", id));

        // Validar que el nuevo nombre no esté en uso por otro sensor
        sensorRepository.findByNombre(requestDTO.getNombre())
                .ifPresent(sensor -> {
                    if (!sensor.getId().equals(id)) {
                        throw new BusinessException("Ya existe otro sensor con el nombre: " + requestDTO.getNombre());
                    }
                });

        // Validar rango de valores si están definidos
        validateValueRange(requestDTO);

        sensorMapper.updateEntityFromDTO(requestDTO, existingSensor);
        Sensor updatedSensor = sensorRepository.save(existingSensor);
        
        log.info("Sensor actualizado exitosamente con ID: {}", updatedSensor.getId());
        return sensorMapper.toResponseDTO(updatedSensor);
    }

    public SensorResponseDTO partialUpdate(Long id, SensorRequestDTO requestDTO) {
        log.info("Actualización parcial del sensor con ID: {}", id);
        
        Sensor existingSensor = sensorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor", id));

        // Solo actualizar campos no nulos
        if (requestDTO.getNombre() != null) {
            sensorRepository.findByNombre(requestDTO.getNombre())
                    .ifPresent(sensor -> {
                        if (!sensor.getId().equals(id)) {
                            throw new BusinessException("Ya existe otro sensor con el nombre: " + requestDTO.getNombre());
                        }
                    });
            existingSensor.setNombre(requestDTO.getNombre());
        }

        if (requestDTO.getTipo() != null) {
            existingSensor.setTipo(requestDTO.getTipo());
        }

        if (requestDTO.getUbicacion() != null) {
            existingSensor.setUbicacion(requestDTO.getUbicacion());
        }

        if (requestDTO.getValor() != null) {
            existingSensor.setValor(requestDTO.getValor());
        }

        if (requestDTO.getUnidad() != null) {
            existingSensor.setUnidad(requestDTO.getUnidad());
        }

        if (requestDTO.getEstado() != null) {
            existingSensor.setEstado(requestDTO.getEstado());
        }

        if (requestDTO.getDescripcion() != null) {
            existingSensor.setDescripcion(requestDTO.getDescripcion());
        }

        if (requestDTO.getValorMinimo() != null) {
            existingSensor.setValorMinimo(requestDTO.getValorMinimo());
        }

        if (requestDTO.getValorMaximo() != null) {
            existingSensor.setValorMaximo(requestDTO.getValorMaximo());
        }

        if (requestDTO.getFrecuenciaLecturaSegundos() != null) {
            existingSensor.setFrecuenciaLecturaSegundos(requestDTO.getFrecuenciaLecturaSegundos());
        }

        if (requestDTO.getActivo() != null) {
            existingSensor.setActivo(requestDTO.getActivo());
        }

        // Validar rango de valores si están definidos
        validateValueRangeForSensor(existingSensor);

        Sensor updatedSensor = sensorRepository.save(existingSensor);
        
        log.info("Sensor actualizado parcialmente exitosamente con ID: {}", updatedSensor.getId());
        return sensorMapper.toResponseDTO(updatedSensor);
    }

    public void delete(Long id) {
        log.info("Eliminando sensor con ID: {}", id);
        
        Sensor sensor = sensorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor", id));
        
        sensorRepository.delete(sensor);
        log.info("Sensor eliminado exitosamente con ID: {}", id);
    }

    public SensorResponseDTO activate(Long id) {
        log.info("Activando sensor con ID: {}", id);
        
        Sensor sensor = sensorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor", id));
        
        sensor.setActivo(true);
        Sensor updatedSensor = sensorRepository.save(sensor);
        
        log.info("Sensor activado exitosamente con ID: {}", id);
        return sensorMapper.toResponseDTO(updatedSensor);
    }

    public SensorResponseDTO deactivate(Long id) {
        log.info("Desactivando sensor con ID: {}", id);
        
        Sensor sensor = sensorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor", id));
        
        sensor.setActivo(false);
        Sensor updatedSensor = sensorRepository.save(sensor);
        
        log.info("Sensor desactivado exitosamente con ID: {}", id);
        return sensorMapper.toResponseDTO(updatedSensor);
    }

    public SensorResponseDTO updateValue(Long id, Double valor) {
        log.info("Actualizando valor del sensor con ID: {} a {}", id, valor);
        
        Sensor sensor = sensorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor", id));
        
        sensor.setValor(valor);
        
        // Validar que el valor esté dentro del rango permitido
        validateValueRangeForSensor(sensor);
        
        Sensor updatedSensor = sensorRepository.save(sensor);
        
        log.info("Valor actualizado exitosamente para sensor con ID: {}", id);
        return sensorMapper.toResponseDTO(updatedSensor);
    }

    public Long countActiveSensors() {
        log.info("Contando sensores activos");
        return sensorRepository.countActiveSensors();
    }

    private void validateValueRange(SensorRequestDTO requestDTO) {
        if (requestDTO.getValorMinimo() != null && requestDTO.getValorMaximo() != null) {
            if (requestDTO.getValorMinimo() >= requestDTO.getValorMaximo()) {
                throw new BusinessException("El valor mínimo debe ser menor que el valor máximo");
            }
        }
    }

    private void validateValueRangeForSensor(Sensor sensor) {
        if (sensor.getValorMinimo() != null && sensor.getValorMaximo() != null) {
            if (sensor.getValor() != null) {
                if (sensor.getValor() < sensor.getValorMinimo() || sensor.getValor() > sensor.getValorMaximo()) {
                    log.warn("Valor {} fuera de rango [{}, {}] para sensor {}", 
                            sensor.getValor(), sensor.getValorMinimo(), sensor.getValorMaximo(), sensor.getId());
                }
            }
        }
    }
}
