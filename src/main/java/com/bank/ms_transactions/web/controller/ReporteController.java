package com.bank.ms_transactions.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import com.bank.ms_transactions.application.dto.EstadoCuentaDTO;
import com.bank.ms_transactions.application.service.ReporteService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/cliente")
    public Mono<ResponseEntity<List<EstadoCuentaDTO>>> generarReporteCliente(
            @RequestParam String clienteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin
    ) {
        return reporteService.generarReporte(fechaInicio, fechaFin, clienteId)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/general")
    public Mono<ResponseEntity<List<EstadoCuentaDTO>>> generarReporteGeneral(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin
    ) {
        return reporteService.generarReporte(fechaInicio, fechaFin)
                .map(ResponseEntity::ok);
    }
}
