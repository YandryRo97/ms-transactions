package com.bank.ms_transactions.application.service;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.bank.ms_transactions.application.dto.CuentaDTO;
import com.bank.ms_transactions.application.mapper.CuentaMapper;
import com.bank.ms_transactions.domain.model.Cuenta;
import com.bank.ms_transactions.domain.repository.CuentaRepository;

@Service
public class CuentaService extends AbstractService<Cuenta, Long, CuentaDTO, CuentaRepository> {

    public CuentaService(CuentaRepository repository) {
        super(repository, LoggerFactory.getLogger(CuentaService.class), "Cuenta");
    }

    @Override
    public CuentaDTO mapToDTO(Cuenta entity) {
        return CuentaMapper.INSTANCE.mapToDTO(entity);
    }

    @Override
    public Cuenta mapToEntity(CuentaDTO cuentaDTO) {
        return CuentaMapper.INSTANCE.mapToEntity(cuentaDTO);
    }

    public CuentaDTO createNewDefaultAccount(CuentaDTO cuentaDTO) {
        return save(cuentaDTO);
    }

    public CuentaDTO updateCuenta(Long id, Cuenta cuenta) throws Throwable {
        CuentaDTO cuentaToUpdate = read(id);
        return update(
                cuentaToUpdate.getId(),
                CuentaDTO.builder()
                        .numeroCuenta(cuenta.getNumeroCuenta())
                        .tipoCuenta(cuenta.getTipoCuenta())
                        .estado(cuenta.getEstado())
                        .clienteId(cuenta.getClienteId())
                        .build()
        );
    }

}