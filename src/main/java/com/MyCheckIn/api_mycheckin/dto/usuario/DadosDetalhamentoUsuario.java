package com.MyCheckIn.api_mycheckin.dto.usuario;

import com.MyCheckIn.api_mycheckin.model.usuario.Role;
import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;

public record DadosDetalhamentoUsuario(
        Integer id,
        String nome,
        String email,
        Boolean ativo,
        Role role
) {
    public DadosDetalhamentoUsuario(Usuario usuario) {
        this(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getAtivo(),
                usuario.getRole()
        );
    }
}