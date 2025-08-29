package com.bank.ms_transactions.application.service;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.ms_transactions.application.dto.MovimientoDTO;
import com.bank.ms_transactions.application.exception.DataNotFound;
import com.bank.ms_transactions.application.exception.InsufficientBalance;
import com.bank.ms_transactions.application.mapper.CuentaMapper;
import com.bank.ms_transactions.application.mapper.MovimientoMapper;
import com.bank.ms_transactions.domain.model.Cuenta;
import com.bank.ms_transactions.domain.model.Movimiento;
import com.bank.ms_transactions.domain.repository.CuentaRepository;
import com.bank.ms_transactions.domain.repository.MovimientoRepository;

import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@Service
public class MovimientoService extends AbstractService<Movimiento, Long, MovimientoDTO, MovimientoRepository> {

    private final CuentaRepository cuentaRepository;
    private final MovimientoMapper movimientoMapper;
    private final CuentaMapper cuentaMapper;

    // Constructor explícito: llama a super(...) y asigna dependencias
    public MovimientoService(MovimientoRepository repository,
                             CuentaRepository cuentaRepository,
                             MovimientoMapper movimientoMapper,
                             CuentaMapper cuentaMapper) {
        super(repository, LoggerFactory.getLogger(MovimientoService.class), "Movimiento");
        this.cuentaRepository = cuentaRepository;
        this.movimientoMapper = movimientoMapper;
        this.cuentaMapper = cuentaMapper;
    }

    @Override
    public MovimientoDTO mapToDTO(Movimiento entity) {
        return movimientoMapper.mapToDTO(entity);
    }

    @Override
    public Movimiento mapToEntity(MovimientoDTO dto) {
        return movimientoMapper.mapToEntity(dto);
    }

    @Transactional
    public MovimientoDTO createMovimiento(MovimientoDTO dto) {
        log.info("DTO recibido: numeroCuenta={}, cuenta.numeroCuenta={}, valor={}, tipo={}",
      dto.getNumeroCuenta(),
      dto.getCuenta() != null ? dto.getCuenta().getNumeroCuenta() : null,
      dto.getValor(),
      dto.getTipoMovimiento());
        String numeroCuenta = dto.getNumeroCuenta();
        if (numeroCuenta == null && dto.getCuenta() != null) {
            numeroCuenta = dto.getCuenta().getNumeroCuenta();
        }
        if (numeroCuenta == null || numeroCuenta.isBlank()) {
            throw new IllegalArgumentException("numeroCuenta faltante en MovimientoDTO");
        }

        var cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new DataNotFound("Cuenta no encontrada"));

        Double sumaMovs = repository.sumSaldoByCuentaId(cuenta.getId());
        double saldoActual = cuenta.getSaldoInicial() + (sumaMovs != null ? sumaMovs : 0d);
        double nuevoSaldo = saldoActual + dto.getValor();
        if (nuevoSaldo < 0) throw new InsufficientBalance("Saldo insuficiente");

        var mov = new Movimiento();
        mov.setCuenta(cuenta); // entidad gestionada
        mov.setFecha(LocalDate.now());
        mov.setTipoMovimiento(dto.getTipoMovimiento());
        mov.setValor(dto.getValor());
        mov.setSaldo(nuevoSaldo);

        var saved = repository.save(mov);
        return mapToDTO(saved);
    }

    @Transactional
    public MovimientoDTO validateMovimiento(MovimientoDTO dto) {
        var cuenta = cuentaRepository.findByNumeroCuenta(dto.getNumeroCuenta())
                .orElseThrow(() -> new DataNotFound("Cuenta no encontrada"));

        Double sumaMovs = repository.sumSaldoByCuentaId(cuenta.getId());
        double saldoActual = cuenta.getSaldoInicial() + (sumaMovs != null ? sumaMovs : 0d);
        double nuevoSaldo = saldoActual + dto.getValor();
        if (nuevoSaldo < 0) throw new InsufficientBalance("Saldo insuficiente");

        return MovimientoDTO.builder()
                .fecha(LocalDate.now())
                .tipoMovimiento(dto.getTipoMovimiento())
                .valor(dto.getValor())
                .saldo(nuevoSaldo)
                .cuenta(cuentaMapper.mapToDTO(cuenta))
                .build();
    }
}
