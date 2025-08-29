package com.bank.ms_transactions.application.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.bank.ms_transactions.application.dto.CuentaDTO;
import com.bank.ms_transactions.domain.model.Cuenta;

@Mapper(componentModel = "spring")
public interface CuentaMapper {

    CuentaMapper INSTANCE = Mappers.getMapper(CuentaMapper.class);

    @Mapping(source = "movimientos", target = "movimientos", ignore = true)
    CuentaDTO mapToDTO(Cuenta cuenta);

    @Mapping(source = "movimientos", target = "movimientos")
    Cuenta mapToEntity(CuentaDTO cuentaDTO);

}
