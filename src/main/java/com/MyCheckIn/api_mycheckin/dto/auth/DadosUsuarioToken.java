package com.MyCheckIn.api_mycheckin.dto.auth;

import com.MyCheckIn.api_mycheckin.model.usuario.Role;
import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;

public record DadosUsuarioToken(
        Integer id,
        String nome,
        String email,
        Role role
) {
    public DadosUsuarioToken(Usuario usuario) {
        this(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getRole()
        );
    }
}