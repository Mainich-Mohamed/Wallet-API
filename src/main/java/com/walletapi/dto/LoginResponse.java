package com.walletapi.dto;

public record LoginResponse(String token, String tokenType, long expiresInSeconds) {
}
