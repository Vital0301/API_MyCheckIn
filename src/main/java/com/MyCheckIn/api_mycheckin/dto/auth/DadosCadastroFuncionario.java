package com.MyCheckIn.api_mycheckin.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record DadosCadastroFuncionario(
        @NotBlank String nome,
        @NotBlank @Email String email,
        @NotBlank String senha
) {
}