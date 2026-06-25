package com.MyCheckIn.api_mycheckin.dto.auth;

public record DadosTokenJWT(
        String token,
        DadosUsuarioToken usuario
) {
}