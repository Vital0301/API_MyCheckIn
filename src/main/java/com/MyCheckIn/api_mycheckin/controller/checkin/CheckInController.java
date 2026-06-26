package com.MyCheckIn.api_mycheckin.controller.checkin;

import com.MyCheckIn.api_mycheckin.dto.checkin.DadosAgendamentoCheckIn;
import com.MyCheckIn.api_mycheckin.dto.checkin.DadosDetalhamentoCheckIn;
import com.MyCheckIn.api_mycheckin.dto.checkin.DadosDisponibilidadeCheckIn;
import com.MyCheckIn.api_mycheckin.dto.checkin.DadosListagemCheckIn;
import com.MyCheckIn.api_mycheckin.model.checkin.CheckIn;
import com.MyCheckIn.api_mycheckin.model.usuario.Role;
import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;
import com.MyCheckIn.api_mycheckin.service.checkin.CheckInService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/checkins")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DadosDetalhamentoCheckIn agendar(
            @RequestBody @Valid DadosAgendamentoCheckIn dados,
            @AuthenticationPrincipal Usuario usuarioLogado
    ) {
        CheckIn checkIn = checkInService.agendar(dados, usuarioLogado);
        return new DadosDetalhamentoCheckIn(checkIn);
    }

    @GetMapping("/meus")
    public List<DadosListagemCheckIn> listarMeus(
            @AuthenticationPrincipal Usuario usuarioLogado
    ) {
        List<CheckIn> checkins;

        if (usuarioLogado.getRole() == Role.FUNCIONARIO) {
            checkins = checkInService.listarDoFuncionario(usuarioLogado);
        } else if (usuarioLogado.getRole() == Role.GERENTE) {
            checkins = checkInService.listarDoGerente(usuarioLogado);
        } else {
            checkins = List.of();
        }

        return checkins.stream()
                .map(DadosListagemCheckIn::new)
                .toList();
    }

    @GetMapping("/disponibilidade")
    public DadosDisponibilidadeCheckIn listarDisponibilidade(
            @RequestParam Integer gerenteId,
            @RequestParam LocalDate data,
            @AuthenticationPrincipal Usuario usuarioLogado
    ) {
        return new DadosDisponibilidadeCheckIn(
                checkInService.listarHorariosDisponiveis(gerenteId, data, usuarioLogado)
        );
    }

    @PostMapping("/{id}/cancelar-funcionario")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelarPeloFuncionario(
            @PathVariable Integer id,
            @AuthenticationPrincipal Usuario usuarioLogado
    ) {
        checkInService.cancelarPeloFuncionario(id, usuarioLogado);
    }

    @PostMapping("/{id}/cancelar-gerente")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelarPeloGerente(
            @PathVariable Integer id,
            @AuthenticationPrincipal Usuario usuarioLogado
    ) {
        checkInService.cancelarPeloGerente(id, usuarioLogado);
    }

    @PostMapping("/{id}/confirmar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmarRealizacao(
            @PathVariable Integer id,
            @AuthenticationPrincipal Usuario usuarioLogado
    ) {
        checkInService.confirmarRealizacao(id, usuarioLogado);
    }
}