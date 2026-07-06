package com.alkaport.sentinel.service;

import com.alkaport.sentinel.dto.SensorRequestDTO;
import com.alkaport.sentinel.dto.SensorResponseDTO;
import com.alkaport.sentinel.exception.BusinessException;
import com.alkaport.sentinel.exception.ResourceNotFoundException;
import com.alkaport.sentinel.mapper.SensorMapper;
import com.alkaport.sentinel.model.Sensor;
import com.alkaport.sentinel.repository.SensorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SensorServiceTest {

    @Mock
    private SensorRepository sensorRepository;

    @Mock
    private SensorMapper sensorMapper;

    @InjectMocks
    private SensorService sensorService;

    private Sensor sensor;
    private SensorRequestDTO requestDTO;
    private SensorResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        sensor = Sensor.builder()
                .id(1L)
                .nombre("Sensor-Temperatura-001")
                .tipo("TEMPERATURA")
                .ubicacion("Planta-Baja")
                .valor(25.5)
                .unidad("°C")
                .estado("ACTIVO")
                .activo(true)
                .fechaCreacion(LocalDateTime.now())
                .build();

        requestDTO = SensorRequestDTO.builder()
                .nombre("Sensor-Temperatura-001")
                .tipo("TEMPERATURA")
                .ubicacion("Planta-Baja")
                .valor(25.5)
                .unidad("°C")
                .estado("ACTIVO")
                .activo(true)
                .build();

        responseDTO = SensorResponseDTO.builder()
                .id(1L)
                .nombre("Sensor-Temperatura-001")
                .tipo("TEMPERATURA")
                .ubicacion("Planta-Baja")
                .valor(25.5)
                .unidad("°C")
                .estado("ACTIVO")
                .activo(true)
                .build();
    }

    @Test
    void findAll_ShouldReturnListOfSensors() {
        when(sensorRepository.findAll()).thenReturn(Arrays.asList(sensor));
        when(sensorMapper.toResponseDTO(any(Sensor.class))).thenReturn(responseDTO);

        List<SensorResponseDTO> result = sensorService.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(sensorRepository, times(1)).findAll();
    }

    @Test
    void findById_WhenSensorExists_ShouldReturnSensor() {
        when(sensorRepository.findById(1L)).thenReturn(Optional.of(sensor));
        when(sensorMapper.toResponseDTO(sensor)).thenReturn(responseDTO);

        SensorResponseDTO result = sensorService.findById(1L);

        assertNotNull(result);
        assertEquals("Sensor-Temperatura-001", result.getNombre());
        verify(sensorRepository, times(1)).findById(1L);
    }

    @Test
    void findById_WhenSensorNotExists_ShouldThrowException() {
        when(sensorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> sensorService.findById(1L));
        verify(sensorRepository, times(1)).findById(1L);
    }

    @Test
    void create_WhenSensorNameNotExists_ShouldCreateSensor() {
        when(sensorRepository.findByNombre("Sensor-Temperatura-001")).thenReturn(Optional.empty());
        when(sensorMapper.toEntity(requestDTO)).thenReturn(sensor);
        when(sensorRepository.save(any(Sensor.class))).thenReturn(sensor);
        when(sensorMapper.toResponseDTO(sensor)).thenReturn(responseDTO);

        SensorResponseDTO result = sensorService.create(requestDTO);

        assertNotNull(result);
        assertEquals("Sensor-Temperatura-001", result.getNombre());
        verify(sensorRepository, times(1)).save(any(Sensor.class));
    }

    @Test
    void create_WhenSensorNameExists_ShouldThrowException() {
        when(sensorRepository.findByNombre("Sensor-Temperatura-001")).thenReturn(Optional.of(sensor));

        assertThrows(BusinessException.class, () -> sensorService.create(requestDTO));
        verify(sensorRepository, never()).save(any(Sensor.class));
    }

    @Test
    void update_WhenSensorExists_ShouldUpdateSensor() {
        when(sensorRepository.findById(1L)).thenReturn(Optional.of(sensor));
        when(sensorRepository.findByNombre("Sensor-Temperatura-001")).thenReturn(Optional.of(sensor));
        when(sensorRepository.save(any(Sensor.class))).thenReturn(sensor);
        when(sensorMapper.toResponseDTO(sensor)).thenReturn(responseDTO);

        SensorResponseDTO result = sensorService.update(1L, requestDTO);

        assertNotNull(result);
        verify(sensorRepository, times(1)).save(any(Sensor.class));
    }

    @Test
    void delete_WhenSensorExists_ShouldDeleteSensor() {
        when(sensorRepository.findById(1L)).thenReturn(Optional.of(sensor));
        doNothing().when(sensorRepository).delete(sensor);

        sensorService.delete(1L);

        verify(sensorRepository, times(1)).delete(sensor);
    }

    @Test
    void activate_WhenSensorExists_ShouldActivateSensor() {
        when(sensorRepository.findById(1L)).thenReturn(Optional.of(sensor));
        when(sensorRepository.save(any(Sensor.class))).thenReturn(sensor);
        when(sensorMapper.toResponseDTO(sensor)).thenReturn(responseDTO);

        SensorResponseDTO result = sensorService.activate(1L);

        assertNotNull(result);
        assertTrue(sensor.getActivo());
        verify(sensorRepository, times(1)).save(any(Sensor.class));
    }

    @Test
    void deactivate_WhenSensorExists_ShouldDeactivateSensor() {
        when(sensorRepository.findById(1L)).thenReturn(Optional.of(sensor));
        when(sensorRepository.save(any(Sensor.class))).thenReturn(sensor);
        when(sensorMapper.toResponseDTO(sensor)).thenReturn(responseDTO);

        SensorResponseDTO result = sensorService.deactivate(1L);

        assertNotNull(result);
        assertFalse(sensor.getActivo());
        verify(sensorRepository, times(1)).save(any(Sensor.class));
    }

    @Test
    void countActiveSensors_ShouldReturnCount() {
        when(sensorRepository.countActiveSensors()).thenReturn(5L);

        Long result = sensorService.countActiveSensors();

        assertEquals(5L, result);
        verify(sensorRepository, times(1)).countActiveSensors();
    }
}
