package com.alkaport.sentinel.controller;

import com.alkaport.sentinel.dto.ApiResponse;
import com.alkaport.sentinel.dto.SensorRequestDTO;
import com.alkaport.sentinel.dto.SensorResponseDTO;
import com.alkaport.sentinel.service.SensorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SensorController.class)
class SensorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SensorService sensorService;

    private SensorResponseDTO responseDTO;
    private SensorRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        responseDTO = SensorResponseDTO.builder()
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
    }

    @Test
    void findAll_ShouldReturnListOfSensors() throws Exception {
        List<SensorResponseDTO> sensors = Arrays.asList(responseDTO);
        when(sensorService.findAll()).thenReturn(sensors);

        mockMvc.perform(get("/api/sensores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].nombre").value("Sensor-Temperatura-001"));
    }

    @Test
    void findById_WhenSensorExists_ShouldReturnSensor() throws Exception {
        when(sensorService.findById(1L)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/sensores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.nombre").value("Sensor-Temperatura-001"));
    }

    @Test
    void create_WhenValidRequest_ShouldCreateSensor() throws Exception {
        when(sensorService.create(any(SensorRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/sensores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.nombre").value("Sensor-Temperatura-001"));
    }

    @Test
    void update_WhenSensorExists_ShouldUpdateSensor() throws Exception {
        when(sensorService.update(eq(1L), any(SensorRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(put("/api/sensores/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.nombre").value("Sensor-Temperatura-001"));
    }

    @Test
    void delete_WhenSensorExists_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/sensores/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void activate_WhenSensorExists_ShouldActivateSensor() throws Exception {
        when(sensorService.activate(1L)).thenReturn(responseDTO);

        mockMvc.perform(patch("/api/sensores/1/activar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void deactivate_WhenSensorExists_ShouldDeactivateSensor() throws Exception {
        when(sensorService.deactivate(1L)).thenReturn(responseDTO);

        mockMvc.perform(patch("/api/sensores/1/desactivar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
