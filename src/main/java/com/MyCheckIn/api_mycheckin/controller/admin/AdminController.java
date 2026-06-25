package com.MyCheckIn.api_mycheckin.controller.admin;

import com.MyCheckIn.api_mycheckin.dto.usuario.DadosCadastroGerente;
import com.MyCheckIn.api_mycheckin.dto.usuario.DadosDetalhamentoUsuario;
import com.MyCheckIn.api_mycheckin.dto.usuario.DadosListagemUsuario;
import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;
import com.MyCheckIn.api_mycheckin.service.usuario.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UsuarioService usuarioService;

    public AdminController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/gerentes")
    @ResponseStatus(HttpStatus.CREATED)
    public DadosDetalhamentoUsuario cadastrarGerente(@RequestBody @Valid DadosCadastroGerente dados) {
        Usuario gerente = usuarioService.cadastrarGerente(dados);
        return new DadosDetalhamentoUsuario(gerente);
    }

    @GetMapping("/gerentes")
    public List<DadosListagemUsuario> listarGerentes() {
        return usuarioService.listarGerentes()
                .stream()
                .map(DadosListagemUsuario::new)
                .toList();
    }

    @PatchMapping("/usuarios/{id}/desativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativarUsuario(@PathVariable Integer id) {
        usuarioService.desativarUsuario(id);
    }

    @PatchMapping("/usuarios/{id}/ativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ativarUsuario(@PathVariable Integer id) {
        usuarioService.ativarUsuario(id);
    }
}