package com.walletapi.dto;

import java.util.UUID;

public record RegisterResponse(UUID id, String email) {
}
