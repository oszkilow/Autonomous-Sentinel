package com.alkaport.sentinel.mapper;

import com.alkaport.sentinel.dto.SensorRequestDTO;
import com.alkaport.sentinel.dto.SensorResponseDTO;
import com.alkaport.sentinel.model.Sensor;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface SensorMapper {

    SensorResponseDTO toResponseDTO(Sensor sensor);

    Sensor toEntity(SensorRequestDTO requestDTO);

    void updateEntityFromDTO(SensorRequestDTO requestDTO, @MappingTarget Sensor sensor);
}
