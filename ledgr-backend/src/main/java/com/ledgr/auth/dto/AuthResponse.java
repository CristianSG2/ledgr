package com.ledgr.auth.dto;

public record AuthResponse(String token, UserDto user) {
}
