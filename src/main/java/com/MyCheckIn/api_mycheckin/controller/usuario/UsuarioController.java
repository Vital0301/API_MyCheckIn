package com.MyCheckIn.api_mycheckin.controller.usuario;

import com.MyCheckIn.api_mycheckin.dto.usuario.DadosGerenteDisponivel;
import com.MyCheckIn.api_mycheckin.model.usuario.Role;
import com.MyCheckIn.api_mycheckin.repository.UsuarioRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/gerentes/ativos")
    public List<DadosGerenteDisponivel> listarGerentesAtivos() {
        return usuarioRepository.findAllByRoleAndAtivoTrue(Role.GERENTE)
                .stream()
                .map(DadosGerenteDisponivel::new)
                .toList();
    }
}