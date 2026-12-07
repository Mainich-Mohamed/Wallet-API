package com.walletapi.model;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

public enum Currency {
    MAD, EUR, USD, GBP, CHF, CAD;

    private static final String SUPPORTED =
            Arrays.stream(values()).map(Enum::name).collect(Collectors.joining(", "));

    public static Currency parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Currency is required");
        }
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unsupported currency: " + raw.trim() + " (supported: " + SUPPORTED + ")");
        }
    }
}
