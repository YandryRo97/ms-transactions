package com.bank.ms_transactions.application.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.bank.ms_transactions.application.dto.MovimientoDTO;
import com.bank.ms_transactions.domain.model.Movimiento;

@Mapper(componentModel = "spring")
public interface MovimientoMapper {
    @Mapping(target = "cuenta", ignore = true)
    MovimientoDTO mapToDTO(Movimiento movimiento);

    @Mapping(target = "cuenta", ignore = true)
    Movimiento mapToEntity(MovimientoDTO dto);
}