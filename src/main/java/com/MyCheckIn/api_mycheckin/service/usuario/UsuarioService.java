package com.MyCheckIn.api_mycheckin.service.usuario;

import com.MyCheckIn.api_mycheckin.dto.usuario.DadosCadastroGerente;
import com.MyCheckIn.api_mycheckin.infra.exception.RecursoNaoEncontradoException;
import com.MyCheckIn.api_mycheckin.infra.exception.RegraDeNegocioException;
import com.MyCheckIn.api_mycheckin.model.usuario.Role;
import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;
import com.MyCheckIn.api_mycheckin.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario cadastrarGerente(DadosCadastroGerente dados) {
        if (usuarioRepository.existsByEmail(dados.email())) {
            throw new RegraDeNegocioException("Já existe um usuário com esse e-mail.");
        }

        Usuario gerente = new Usuario();
        gerente.setNome(dados.nome());
        gerente.setEmail(dados.email());
        gerente.setSenha(passwordEncoder.encode(dados.senha()));
        gerente.setAtivo(true);
        gerente.setRole(Role.GERENTE);

        return usuarioRepository.save(gerente);
    }

    public List<Usuario> listarGerentes() {
        return usuarioRepository.findAllByRole(Role.GERENTE);
    }

    public void desativarUsuario(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        usuario.exclusaoLogica();
        usuarioRepository.save(usuario);
    }

    public void ativarUsuario(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        usuario.ativar();
        usuarioRepository.save(usuario);
    }
}