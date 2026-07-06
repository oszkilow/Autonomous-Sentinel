package com.alkaport.sentinel.controller;

import com.alkaport.sentinel.dto.ApiResponse;
import com.alkaport.sentinel.dto.SensorRequestDTO;
import com.alkaport.sentinel.dto.SensorResponseDTO;
import com.alkaport.sentinel.service.SensorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sensores")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Sensores", description = "API para la gestión de sensores IoT")
public class SensorController {

    private final SensorService sensorService;

    @GetMapping
    @Operation(summary = "Obtener todos los sensores", description = "Retorna una lista completa de todos los sensores registrados")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lista de sensores obtenida exitosamente")
    })
    public ResponseEntity<ApiResponse<List<SensorResponseDTO>>> findAll() {
        log.info("GET /api/sensores - Obteniendo todos los sensores");
        List<SensorResponseDTO> sensores = sensorService.findAll();
        return ResponseEntity.ok(ApiResponse.success(sensores));
    }

    @GetMapping("/paginados")
    @Operation(summary = "Obtener sensores con paginación", description = "Retorna una página de sensores con paginación y ordenamiento")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Página de sensores obtenida exitosamente")
    })
    public ResponseEntity<ApiResponse<Page<SensorResponseDTO>>> findAllPaginated(
            @Parameter(description = "Número de página (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Campo de ordenamiento") @RequestParam(defaultValue = "nombre") String sort,
            @Parameter(description = "Dirección de ordenamiento") @RequestParam(defaultValue = "asc") String direction) {
        
        log.info("GET /api/sensores/paginados - page: {}, size: {}, sort: {}, direction: {}", page, size, sort, direction);
        
        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        Page<SensorResponseDTO> sensores = sensorService.findAll(pageable);
        
        return ResponseEntity.ok(ApiResponse.success(sensores));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener sensor por ID", description = "Retorna un sensor específico por su ID")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sensor encontrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Sensor no encontrado")
    })
    public ResponseEntity<ApiResponse<SensorResponseDTO>> findById(
            @Parameter(description = "ID del sensor") @PathVariable Long id) {
        log.info("GET /api/sensores/{} - Buscando sensor por ID", id);
        SensorResponseDTO sensor = sensorService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(sensor));
    }

    @GetMapping("/nombre/{nombre}")
    @Operation(summary = "Obtener sensor por nombre", description = "Retorna un sensor específico por su nombre")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sensor encontrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Sensor no encontrado")
    })
    public ResponseEntity<ApiResponse<SensorResponseDTO>> findByNombre(
            @Parameter(description = "Nombre del sensor") @PathVariable String nombre) {
        log.info("GET /api/sensores/nombre/{} - Buscando sensor por nombre", nombre);
        SensorResponseDTO sensor = sensorService.findByNombre(nombre);
        return ResponseEntity.ok(ApiResponse.success(sensor));
    }

    @GetMapping("/tipo/{tipo}")
    @Operation(summary = "Obtener sensores por tipo", description = "Retorna todos los sensores de un tipo específico")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lista de sensores obtenida")
    })
    public ResponseEntity<ApiResponse<List<SensorResponseDTO>>> findByTipo(
            @Parameter(description = "Tipo de sensor") @PathVariable String tipo) {
        log.info("GET /api/sensores/tipo/{} - Buscando sensores por tipo", tipo);
        List<SensorResponseDTO> sensores = sensorService.findByTipo(tipo);
        return ResponseEntity.ok(ApiResponse.success(sensores));
    }

    @GetMapping("/ubicacion/{ubicacion}")
    @Operation(summary = "Obtener sensores por ubicación", description = "Retorna todos los sensores en una ubicación específica")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lista de sensores obtenida")
    })
    public ResponseEntity<ApiResponse<List<SensorResponseDTO>>> findByUbicacion(
            @Parameter(description = "Ubicación de los sensores") @PathVariable String ubicacion) {
        log.info("GET /api/sensores/ubicacion/{} - Buscando sensores por ubicación", ubicacion);
        List<SensorResponseDTO> sensores = sensorService.findByUbicacion(ubicacion);
        return ResponseEntity.ok(ApiResponse.success(sensores));
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Obtener sensores por estado", description = "Retorna todos los sensores con un estado específico")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lista de sensores obtenida")
    })
    public ResponseEntity<ApiResponse<List<SensorResponseDTO>>> findByEstado(
            @Parameter(description = "Estado de los sensores") @PathVariable String estado) {
        log.info("GET /api/sensores/estado/{} - Buscando sensores por estado", estado);
        List<SensorResponseDTO> sensores = sensorService.findByEstado(estado);
        return ResponseEntity.ok(ApiResponse.success(sensores));
    }

    @GetMapping("/activos")
    @Operation(summary = "Obtener sensores activos", description = "Retorna todos los sensores que están activos")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lista de sensores activos obtenida")
    })
    public ResponseEntity<ApiResponse<List<SensorResponseDTO>>> findActiveSensors() {
        log.info("GET /api/sensores/activos - Buscando sensores activos");
        List<SensorResponseDTO> sensores = sensorService.findActiveSensors();
        return ResponseEntity.ok(ApiResponse.success(sensores));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar sensores por keyword", description = "Busca sensores por nombre, ubicación o descripción que contengan el keyword")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resultados de búsqueda obtenidos")
    })
    public ResponseEntity<ApiResponse<List<SensorResponseDTO>>> searchByKeyword(
            @Parameter(description = "Keyword de búsqueda") @RequestParam String keyword) {
        log.info("GET /api/sensores/buscar?keyword={} - Buscando sensores por keyword", keyword);
        List<SensorResponseDTO> sensores = sensorService.searchByKeyword(keyword);
        return ResponseEntity.ok(ApiResponse.success(sensores));
    }

    @GetMapping("/rango")
    @Operation(summary = "Obtener sensores por rango de valores", description = "Retorna sensores activos con valores dentro del rango especificado")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lista de sensores obtenida")
    })
    public ResponseEntity<ApiResponse<List<SensorResponseDTO>>> findSensorsWithValueRange(
            @Parameter(description = "Valor mínimo") @RequestParam Double min,
            @Parameter(description = "Valor máximo") @RequestParam Double max) {
        log.info("GET /api/sensores/rango?min={}&max={} - Buscando sensores por rango de valores", min, max);
        List<SensorResponseDTO> sensores = sensorService.findSensorsWithValueRange(min, max);
        return ResponseEntity.ok(ApiResponse.success(sensores));
    }

    @GetMapping("/fuera-rango")
    @Operation(summary = "Obtener sensores fuera de rango", description = "Retorna sensores cuyos valores están fuera de su rango permitido")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lista de sensores fuera de rango obtenida")
    })
    public ResponseEntity<ApiResponse<List<SensorResponseDTO>>> findSensorsOutOfRange() {
        log.info("GET /api/sensores/fuera-rango - Buscando sensores fuera de rango");
        List<SensorResponseDTO> sensores = sensorService.findSensorsOutOfRange();
        return ResponseEntity.ok(ApiResponse.success(sensores));
    }

    @PostMapping
    @Operation(summary = "Crear nuevo sensor", description = "Crea un nuevo sensor con los datos proporcionados")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Sensor creado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Error de validación")
    })
    public ResponseEntity<ApiResponse<SensorResponseDTO>> create(
            @Valid @RequestBody SensorRequestDTO requestDTO) {
        log.info("POST /api/sensores - Creando nuevo sensor: {}", requestDTO.getNombre());
        SensorResponseDTO sensor = sensorService.create(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Sensor creado exitosamente", sensor));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar sensor completo", description = "Actualiza completamente un sensor existente")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sensor actualizado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Sensor no encontrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Error de validación")
    })
    public ResponseEntity<ApiResponse<SensorResponseDTO>> update(
            @Parameter(description = "ID del sensor") @PathVariable Long id,
            @Valid @RequestBody SensorRequestDTO requestDTO) {
        log.info("PUT /api/sensores/{} - Actualizando sensor", id);
        SensorResponseDTO sensor = sensorService.update(id, requestDTO);
        return ResponseEntity.ok(ApiResponse.success("Sensor actualizado exitosamente", sensor));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Actualización parcial de sensor", description = "Actualiza solo los campos proporcionados de un sensor")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sensor actualizado parcialmente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Sensor no encontrado")
    })
    public ResponseEntity<ApiResponse<SensorResponseDTO>> partialUpdate(
            @Parameter(description = "ID del sensor") @PathVariable Long id,
            @RequestBody SensorRequestDTO requestDTO) {
        log.info("PATCH /api/sensores/{} - Actualización parcial de sensor", id);
        SensorResponseDTO sensor = sensorService.partialUpdate(id, requestDTO);
        return ResponseEntity.ok(ApiResponse.success("Sensor actualizado parcialmente", sensor));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar sensor", description = "Elimina un sensor por su ID")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Sensor eliminado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Sensor no encontrado")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID del sensor") @PathVariable Long id) {
        log.info("DELETE /api/sensores/{} - Eliminando sensor", id);
        sensorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activar")
    @Operation(summary = "Activar sensor", description = "Activa un sensor específico")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sensor activado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Sensor no encontrado")
    })
    public ResponseEntity<ApiResponse<SensorResponseDTO>> activate(
            @Parameter(description = "ID del sensor") @PathVariable Long id) {
        log.info("PATCH /api/sensores/{}/activar - Activando sensor", id);
        SensorResponseDTO sensor = sensorService.activate(id);
        return ResponseEntity.ok(ApiResponse.success("Sensor activado", sensor));
    }

    @PatchMapping("/{id}/desactivar")
    @Operation(summary = "Desactivar sensor", description = "Desactiva un sensor específico")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sensor desactivado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Sensor no encontrado")
    })
    public ResponseEntity<ApiResponse<SensorResponseDTO>> deactivate(
            @Parameter(description = "ID del sensor") @PathVariable Long id) {
        log.info("PATCH /api/sensores/{}/desactivar - Desactivando sensor", id);
        SensorResponseDTO sensor = sensorService.deactivate(id);
        return ResponseEntity.ok(ApiResponse.success("Sensor desactivado", sensor));
    }

    @PatchMapping("/{id}/valor")
    @Operation(summary = "Actualizar valor del sensor", description = "Actualiza solo el valor de un sensor")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Valor actualizado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Sensor no encontrado")
    })
    public ResponseEntity<ApiResponse<SensorResponseDTO>> updateValue(
            @Parameter(description = "ID del sensor") @PathVariable Long id,
            @Parameter(description = "Nuevo valor") @RequestParam Double valor) {
        log.info("PATCH /api/sensores/{}/valor?value={} - Actualizando valor del sensor", id, valor);
        SensorResponseDTO sensor = sensorService.updateValue(id, valor);
        return ResponseEntity.ok(ApiResponse.success("Valor actualizado", sensor));
    }

    @GetMapping("/estadisticas/activos")
    @Operation(summary = "Contar sensores activos", description = "Retorna el número total de sensores activos")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Conteo obtenido exitosamente")
    })
    public ResponseEntity<ApiResponse<Long>> countActiveSensors() {
        log.info("GET /api/sensores/estadisticas/activos - Contando sensores activos");
        Long count = sensorService.countActiveSensors();
        return ResponseEntity.ok(ApiResponse.success(count));
    }
}