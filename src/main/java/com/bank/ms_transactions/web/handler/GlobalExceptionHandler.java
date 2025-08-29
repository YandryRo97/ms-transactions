package com.bank.ms_transactions.web.handler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;

import com.bank.ms_transactions.application.dto.ErrorDTO;
import com.bank.ms_transactions.application.exception.DataNotFound;
import com.bank.ms_transactions.application.exception.InsufficientBalance;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(DataNotFound.class)
  public ResponseEntity<ErrorDTO> handleDataNotFound(
      DataNotFound ex, ServerWebExchange exchange) {
    var err = new ErrorDTO(
        LocalDateTime.now(),
        ex.getMessage(),
        exchange.getRequest().getPath().value()
    );
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
  }

  @ExceptionHandler(InsufficientBalance.class)
  public ResponseEntity<ErrorDTO> handleInsufficient(
      InsufficientBalance ex, ServerWebExchange exchange) {
    var err = new ErrorDTO(
        LocalDateTime.now(),
        ex.getMessage(),
        exchange.getRequest().getPath().value()
    );
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorDTO> handleAny(
      Exception ex, ServerWebExchange exchange) {
    var err = new ErrorDTO(
        LocalDateTime.now(),
        ex.getMessage(),
        exchange.getRequest().getPath().value()
    );
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
  }
}
