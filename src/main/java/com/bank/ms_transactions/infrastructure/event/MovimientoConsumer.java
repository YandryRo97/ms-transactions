package com.bank.ms_transactions.infrastructure.event;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import com.bank.ms_transactions.application.dto.MovimientoDTO;
import com.bank.ms_transactions.application.exception.DataNotFound;
import com.bank.ms_transactions.application.exception.InsufficientBalance;
import com.bank.ms_transactions.application.service.MovimientoService;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class MovimientoConsumer {

    private final Logger log = LoggerFactory.getLogger(MovimientoConsumer.class);

    private final MovimientoService movimientoService;
    private final RedisTemplate<Long, Object> redisTemplate;

    @RabbitListener(queues = "movimientos.queue")
    public void procesarMovimiento(MovimientoDTO dto) {
        log.info("Mensaje recibido: {}", dto);
        try {
            var saved = movimientoService.createMovimiento(dto); // ya guardó en DB

            try {
                marcarMovimientoProcesado(saved.getId()); //si Redis falla, no abortar
            } catch (org.springframework.data.redis.RedisConnectionFailureException r) {
                log.warn("No se pudo marcar en Redis; continúo. Causa: {}", r.getMessage());
                // NO re-lances excepción aquí
            }

            log.info("Guardado id={}", saved.getId());
        } catch (InsufficientBalance | DataNotFound e) {
            // Errores de negocio: NO reintentar, rechazar sin requeue
            throw new org.springframework.amqp.AmqpRejectAndDontRequeueException(e);
        } catch (Exception e) {
            // Decide si quieres reintentos; si no, rechaza sin requeue
            throw new org.springframework.amqp.AmqpRejectAndDontRequeueException(e);
        }
    }

    public boolean esMovimientoProcesado(Long idMovimiento) {
        return idMovimiento != null && redisTemplate.hasKey(idMovimiento);
    }

    public void marcarMovimientoProcesado(Long idMovimiento) {
        redisTemplate.opsForValue().set(idMovimiento, "PROCESADO", Duration.ofMinutes(10));
    }

}