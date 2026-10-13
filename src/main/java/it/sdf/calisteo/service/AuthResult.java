package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.UtenteResponseDto;

public record AuthResult(String accessToken, UtenteResponseDto utente, String refreshToken) {
}
