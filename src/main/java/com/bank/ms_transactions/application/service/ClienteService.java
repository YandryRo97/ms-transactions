package com.bank.ms_transactions.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.bank.ms_transactions.application.dto.ClienteDTO;
import com.bank.ms_transactions.application.exception.DataNotFound;

import reactor.core.publisher.Mono;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final WebClient webClient;

    /**
     * Método síncrono que obtiene la información de un cliente por su id
     * @param clienteId
     * @return
     */

    public Mono<ClienteDTO> getClientById(String id) {
        return webClient.get()
                .uri("/clientes/{id}", id)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,
                        res -> Mono.error(new DataNotFound("Cliente no encontrado: " + id)))
                .onStatus(HttpStatusCode::is5xxServerError,
                        res -> Mono.error(new RuntimeException("Error en ms-clients")))
                .bodyToMono(ClienteDTO.class);
    }

}