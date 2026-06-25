package com.MyCheckIn.api_mycheckin.controller.auth;

import com.MyCheckIn.api_mycheckin.dto.auth.DadosCadastroFuncionario;
import com.MyCheckIn.api_mycheckin.dto.auth.DadosLogin;
import com.MyCheckIn.api_mycheckin.dto.auth.DadosTokenJWT;
import com.MyCheckIn.api_mycheckin.dto.auth.DadosUsuarioToken;
import com.MyCheckIn.api_mycheckin.dto.usuario.DadosDetalhamentoUsuario;
import com.MyCheckIn.api_mycheckin.infra.security.TokenService;
import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;
import com.MyCheckIn.api_mycheckin.service.auth.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthController(
            AuthService authService,
            AuthenticationManager authenticationManager,
            TokenService tokenService
    ) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping("/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    public DadosDetalhamentoUsuario cadastrarFuncionario(@RequestBody @Valid DadosCadastroFuncionario dados) {
        Usuario usuario = authService.cadastrarFuncionario(dados);
        return new DadosDetalhamentoUsuario(usuario);
    }

    @PostMapping("/login")
    public DadosTokenJWT login(@RequestBody @Valid DadosLogin dados) {
        var authenticationToken =
                new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());

        var authentication = authenticationManager.authenticate(authenticationToken);
        Usuario usuario = (Usuario) authentication.getPrincipal();

        String token = tokenService.gerarToken(usuario);

        return new DadosTokenJWT(
                token,
                new DadosUsuarioToken(usuario)
        );
    }
}