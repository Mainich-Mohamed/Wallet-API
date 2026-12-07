package com.walletapi.dto;

import com.walletapi.model.Account;
import com.walletapi.model.AccountStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        String accountNumber,
        String currency,
        String availableBalance,
        String reservedBalance,
        AccountStatus status,
        Instant createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getIban(),
                account.getCurrency(),
                money(account.getAvailableBalance()),
                money(account.getReservedBalance()),
                account.getStatus(),
                account.getCreatedAt());
    }

    private static String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.UNNECESSARY).toPlainString();
    }
}
