package com.walletapi.dto;

import com.walletapi.model.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record StatusChangeRequest(@NotNull AccountStatus status) {
}
