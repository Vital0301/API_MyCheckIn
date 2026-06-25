package com.MyCheckIn.api_mycheckin.repository;

import com.MyCheckIn.api_mycheckin.model.checkin.CheckIn;
import com.MyCheckIn.api_mycheckin.model.checkin.StatusCheckIn;
import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CheckInRepository extends JpaRepository<CheckIn, Integer> {

    List<CheckIn> findAllByFuncionario(Usuario funcionario);

    List<CheckIn> findAllByGerente(Usuario gerente);

    List<CheckIn> findAllByFuncionarioId(Integer funcionarioId);

    List<CheckIn> findAllByGerenteId(Integer gerenteId);

    List<CheckIn> findAllByFuncionarioIdAndStatusNotInAndDataBetween(
            Integer funcionarioId,
            List<StatusCheckIn> statusIgnorados,
            LocalDateTime inicioJanela,
            LocalDateTime fimJanela
    );

    List<CheckIn> findAllByGerenteIdAndStatusNotInAndDataBetween(
            Integer gerenteId,
            List<StatusCheckIn> statusIgnorados,
            LocalDateTime inicioJanela,
            LocalDateTime fimJanela
    );
}