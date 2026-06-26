package com.MyCheckIn.api_mycheckin.service.checkin;

import com.MyCheckIn.api_mycheckin.dto.checkin.DadosAgendamentoCheckIn;
import com.MyCheckIn.api_mycheckin.infra.exception.AcessoNegadoException;
import com.MyCheckIn.api_mycheckin.infra.exception.RecursoNaoEncontradoException;
import com.MyCheckIn.api_mycheckin.infra.exception.RegraDeNegocioException;
import com.MyCheckIn.api_mycheckin.model.checkin.CheckIn;
import com.MyCheckIn.api_mycheckin.model.checkin.StatusCheckIn;
import com.MyCheckIn.api_mycheckin.model.usuario.Role;
import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;
import com.MyCheckIn.api_mycheckin.repository.CheckInRepository;
import com.MyCheckIn.api_mycheckin.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final UsuarioRepository usuarioRepository;

    public CheckInService(CheckInRepository checkInRepository, UsuarioRepository usuarioRepository) {
        this.checkInRepository = checkInRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public CheckIn agendar(DadosAgendamentoCheckIn dados, Usuario funcionarioLogado) {
        if (funcionarioLogado.getRole() != Role.FUNCIONARIO) {
            throw new AcessoNegadoException("Apenas funcionários podem agendar check-ins.");
        }

        if (!Boolean.TRUE.equals(funcionarioLogado.getAtivo())) {
            throw new RegraDeNegocioException("Funcionário inativo não pode agendar check-ins.");
        }

        Usuario gerente = usuarioRepository.findById(dados.gerenteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Gerente não encontrado."));

        if (gerente.getRole() != Role.GERENTE) {
            throw new RegraDeNegocioException("O usuário informado não é um gerente.");
        }

        if (!Boolean.TRUE.equals(gerente.getAtivo())) {
            throw new RegraDeNegocioException("O gerente informado está inativo.");
        }

        validarConflitoHorario(funcionarioLogado, gerente, dados.data());

        CheckIn checkIn = new CheckIn();
        checkIn.setFuncionario(funcionarioLogado);
        checkIn.setGerente(gerente);
        checkIn.setData(dados.data());
        checkIn.setStatus(StatusCheckIn.AGENDADO);

        return checkInRepository.save(checkIn);
    }

    public List<CheckIn> listarDoFuncionario(Usuario funcionario) {
        return checkInRepository.findAllByFuncionario(funcionario);
    }

    public List<CheckIn> listarDoGerente(Usuario gerente) {
        return checkInRepository.findAllByGerente(gerente);
    }

    public void cancelarPeloFuncionario(Integer checkInId, Usuario funcionarioLogado) {
        CheckIn checkIn = buscarCheckIn(checkInId);

        if (!checkIn.getFuncionario().getId().equals(funcionarioLogado.getId())) {
            throw new AcessoNegadoException("Você não pode cancelar um check-in de outro funcionário.");
        }

        validarAlteracaoDeStatus(checkIn);

        checkIn.cancelarPeloFuncionario();
        checkInRepository.save(checkIn);
    }

    public void cancelarPeloGerente(Integer checkInId, Usuario gerenteLogado) {
        CheckIn checkIn = buscarCheckIn(checkInId);

        if (!checkIn.getGerente().getId().equals(gerenteLogado.getId())) {
            throw new AcessoNegadoException("Você não pode cancelar um check-in de outro gerente.");
        }

        validarAlteracaoDeStatus(checkIn);

        checkIn.cancelarPeloGerente();
        checkInRepository.save(checkIn);
    }

    public void confirmarRealizacao(Integer checkInId, Usuario funcionarioLogado) {
        CheckIn checkIn = buscarCheckIn(checkInId);

        if (!checkIn.getFuncionario().getId().equals(funcionarioLogado.getId())) {
            throw new AcessoNegadoException("Você não pode confirmar um check-in de outro funcionário.");
        }

        if (checkIn.estaCancelado()) {
            throw new RegraDeNegocioException("Não é possível confirmar um check-in cancelado.");
        }

        if (checkIn.getStatus() == StatusCheckIn.REALIZADO) {
            throw new RegraDeNegocioException("Este check-in já foi confirmado como realizado.");
        }

        checkIn.confirmarRealizacao();
        checkInRepository.save(checkIn);
    }

    private CheckIn buscarCheckIn(Integer id) {
        return checkInRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Check-in não encontrado."));
    }

    private void validarAlteracaoDeStatus(CheckIn checkIn) {
        if (checkIn.estaCancelado()) {
            throw new RegraDeNegocioException("Este check-in já está cancelado.");
        }

        if (checkIn.getStatus() == StatusCheckIn.REALIZADO) {
            throw new RegraDeNegocioException("Não é possível alterar um check-in já realizado.");
        }
    }

    private void validarConflitoHorario(Usuario funcionario, Usuario gerente, LocalDateTime novoInicio) {
        LocalDateTime novoFim = novoInicio.plusHours(1);

        List<StatusCheckIn> statusIgnorados = List.of(
                StatusCheckIn.CANCELADO_PELO_FUNCIONARIO,
                StatusCheckIn.CANCELADO_PELO_GERENTE
        );

        validarConflitoFuncionario(funcionario, novoInicio, novoFim, statusIgnorados);
        validarConflitoGerente(gerente, novoInicio, novoFim, statusIgnorados);
    }

    private void validarConflitoFuncionario(
            Usuario funcionario,
            LocalDateTime novoInicio,
            LocalDateTime novoFim,
            List<StatusCheckIn> statusIgnorados
    ) {
        LocalDateTime inicioBusca = novoInicio.minusHours(1).plusMinutes(1);
        LocalDateTime fimBusca = novoFim.minusMinutes(1);

        List<CheckIn> checkInsDoFuncionario =
                checkInRepository.findAllByFuncionarioIdAndStatusNotInAndDataBetween(
                        funcionario.getId(),
                        statusIgnorados,
                        inicioBusca,
                        fimBusca
                );

        boolean conflito = checkInsDoFuncionario.stream()
                .anyMatch(checkIn -> horariosConflitam(
                        checkIn.getData(),
                        checkIn.getData().plusHours(1),
                        novoInicio,
                        novoFim
                ));

        if (conflito) {
            throw new RegraDeNegocioException("Você já possui um check-in que conflita com esse horário.");
        }
    }

    private void validarConflitoGerente(
            Usuario gerente,
            LocalDateTime novoInicio,
            LocalDateTime novoFim,
            List<StatusCheckIn> statusIgnorados
    ) {
        LocalDateTime inicioBusca = novoInicio.minusHours(1).plusMinutes(1);
        LocalDateTime fimBusca = novoFim.minusMinutes(1);

        List<CheckIn> checkInsDoGerente =
                checkInRepository.findAllByGerenteIdAndStatusNotInAndDataBetween(
                        gerente.getId(),
                        statusIgnorados,
                        inicioBusca,
                        fimBusca
                );

        boolean conflito = checkInsDoGerente.stream()
                .anyMatch(checkIn -> horariosConflitam(
                        checkIn.getData(),
                        checkIn.getData().plusHours(1),
                        novoInicio,
                        novoFim
                ));

        if (conflito) {
            throw new RegraDeNegocioException("O gerente selecionado já possui um check-in que conflita com esse horário.");
        }
    }

    private boolean horariosConflitam(
            LocalDateTime inicioExistente,
            LocalDateTime fimExistente,
            LocalDateTime novoInicio,
            LocalDateTime novoFim
    ) {
        return novoInicio.isBefore(fimExistente) && novoFim.isAfter(inicioExistente);
    }

    public List<String> listarHorariosDisponiveis(Integer gerenteId, java.time.LocalDate data, Usuario funcionarioLogado) {
    Usuario gerente = usuarioRepository.findById(gerenteId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Gerente não encontrado."));

    if (gerente.getRole() != Role.GERENTE) {
        throw new RegraDeNegocioException("O usuário informado não é um gerente.");
    }

    List<String> horarios = List.of(
            "08:00", "08:30", "09:00", "09:30",
            "10:00", "10:30", "11:00", "11:30",
            "12:00", "12:30", "13:00", "13:30",
            "14:00", "14:30", "15:00", "15:30",
            "16:00", "16:30", "17:00", "17:30",
            "18:00"
    );

    return horarios.stream()
            .filter(hora -> {
                java.time.LocalDateTime inicio = java.time.LocalDateTime.parse(data + "T" + hora + ":00");

                try {
                    validarConflitoHorario(funcionarioLogado, gerente, inicio);
                    return true;
                } catch (RuntimeException e) {
                    return false;
                }
            })
            .toList();
}
}