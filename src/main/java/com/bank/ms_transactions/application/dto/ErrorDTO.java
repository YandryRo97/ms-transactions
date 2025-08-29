package com.bank.ms_transactions.application.dto;

import java.time.LocalDateTime;

public record ErrorDTO(LocalDateTime timestamp, String message, String details) {}