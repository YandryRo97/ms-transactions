package com.bank.ms_transactions.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import com.bank.ms_transactions.application.dto.ClienteDTO;
import com.bank.ms_transactions.application.dto.EstadoCuentaDTO;
import com.bank.ms_transactions.application.dto.MovimientoDTO;
import com.bank.ms_transactions.application.exception.DataNotFound;
import com.bank.ms_transactions.domain.model.Cuenta;
import com.bank.ms_transactions.domain.model.Movimiento;
import com.bank.ms_transactions.domain.repository.CuentaRepository;
import com.bank.ms_transactions.domain.repository.MovimientoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final MovimientoRepository movimientoRepository; // JPA (bloqueante)
    private final CuentaRepository cuentaRepository;         // JPA (bloqueante)
    private final ClienteService clienteService;             // WebClient REACTIVO

    public Mono<List<EstadoCuentaDTO>> generarReporte(LocalDate fechaInicial, LocalDate fechaFinal) {
        return generarReporte(fechaInicial, fechaFinal, null);
    }

    public Mono<List<EstadoCuentaDTO>> generarReporte(LocalDate fechaInicial, LocalDate fechaFinal, String clienteId) {

        // 1) Cargar cuentas en hilo elástico (JPA bloqueante)
        Mono<List<Cuenta>> cuentasMono = Mono.fromCallable(() -> {
                    if (clienteId == null || clienteId.isBlank()) {
                        return cuentaRepository.findAll();
                    } else {
                        return cuentaRepository.findByClienteId(clienteId);
                    }
                })
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(list -> {
                    if (list == null || list.isEmpty()) {
                        return Mono.error(new DataNotFound(
                                clienteId == null ? "No se encontraron cuentas"
                                                   : "No se encontraron cuentas para el cliente"));
                    }
                    return Mono.just(list);
                });

        // 2) Por cada cuenta, traer cliente (reactivo) + movimientos (bloqueante -> elástico)
        return cuentasMono
                .flatMapMany(Flux::fromIterable)
                .flatMap(cuenta ->
                        Mono.zip(
                                // Cliente por id (reactivo, sin bloquear)
                                clienteService.getClientById(cuenta.getClienteId()),
                                // Movimientos de la cuenta entre fechas (bloqueante -> elástico)
                                Mono.fromCallable(() ->
                                        movimientoRepository.findByCuentaIdAndFechaBetween(
                                                cuenta.getId(), fechaInicial, fechaFinal))
                                    .subscribeOn(Schedulers.boundedElastic()),
                                // Suma de valores (puede devolver null) (bloqueante -> elástico)
                                Mono.fromCallable(() -> movimientoRepository.sumSaldoByCuentaId(cuenta.getId()))
                                    .subscribeOn(Schedulers.boundedElastic())
                        ).map(tuple -> {
                            ClienteDTO cliente = tuple.getT1();
                            List<Movimiento> movimientos = tuple.getT2();
                            Double sumaMovs = tuple.getT3() != null ? tuple.getT3() : 0d;

                            List<MovimientoDTO> movimientoDTOList = movimientos.stream()
                                    .map(mov -> MovimientoDTO.builder()
                                            .fecha(mov.getFecha())
                                            .cliente(cliente.getNombre())
                                            .numeroCuenta(cuenta.getNumeroCuenta())
                                            .tipoCuenta(cuenta.getTipoCuenta())
                                            .tipoMovimiento(mov.getTipoMovimiento())
                                            .saldoInicial(mov.getSaldo() - mov.getValor())
                                            .valor(mov.getValor())
                                            .saldo(mov.getSaldo())
                                            .build())
                                    .collect(Collectors.toList());

                            return EstadoCuentaDTO.builder()
                                    .numeroCuenta(cuenta.getNumeroCuenta())
                                    .cliente(cliente.getNombre())
                                    .tipoCuenta(cuenta.getTipoCuenta())
                                    .saldoInicial(cuenta.getSaldoInicial())
                                    .saldoActual(cuenta.getSaldoInicial() + sumaMovs)
                                    .movimientos(movimientoDTOList)
                                    .build();
                        })
                )
                .collectList();
    }
}
