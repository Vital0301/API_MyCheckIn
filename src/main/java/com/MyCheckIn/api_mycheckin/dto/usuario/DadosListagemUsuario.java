package com.MyCheckIn.api_mycheckin.dto.usuario;

import com.MyCheckIn.api_mycheckin.model.usuario.Role;
import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;

public record DadosListagemUsuario(
        Integer id,
        String nome,
        String email,
        Boolean ativo,
        Role role
) {
    public DadosListagemUsuario(Usuario usuario) {
        this(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getAtivo(),
                usuario.getRole()
        );
    }
}