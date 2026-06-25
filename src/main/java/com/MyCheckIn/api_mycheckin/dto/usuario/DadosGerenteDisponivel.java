package com.MyCheckIn.api_mycheckin.dto.usuario;

import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;

public record DadosGerenteDisponivel(
        Integer id,
        String nome,
        String email
) {
    public DadosGerenteDisponivel(Usuario usuario) {
        this(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail()
        );
    }
}