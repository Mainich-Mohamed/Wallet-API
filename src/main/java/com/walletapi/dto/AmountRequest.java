package com.walletapi.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AmountRequest(@NotNull BigDecimal amount) {
}
