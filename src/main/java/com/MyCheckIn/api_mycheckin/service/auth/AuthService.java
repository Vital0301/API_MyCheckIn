package com.MyCheckIn.api_mycheckin.service.auth;

import com.MyCheckIn.api_mycheckin.dto.auth.DadosCadastroFuncionario;
import com.MyCheckIn.api_mycheckin.infra.exception.RegraDeNegocioException;
import com.MyCheckIn.api_mycheckin.model.usuario.Role;
import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;
import com.MyCheckIn.api_mycheckin.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario cadastrarFuncionario(DadosCadastroFuncionario dados) {
        if (usuarioRepository.existsByEmail(dados.email())) {
            throw new RegraDeNegocioException("Já existe um usuário com esse e-mail.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dados.nome());
        usuario.setEmail(dados.email());
        usuario.setSenha(passwordEncoder.encode(dados.senha()));
        usuario.setAtivo(true);
        usuario.setRole(Role.FUNCIONARIO);

        return usuarioRepository.save(usuario);
    }
}