package com.MyCheckIn.api_mycheckin.dto.checkin;

import com.MyCheckIn.api_mycheckin.model.checkin.CheckIn;
import com.MyCheckIn.api_mycheckin.model.checkin.StatusCheckIn;

import java.time.LocalDateTime;

public record DadosDetalhamentoCheckIn(
        Integer id,
        Integer funcionarioId,
        String funcionarioNome,
        Integer gerenteId,
        String gerenteNome,
        LocalDateTime dataInicio,
        LocalDateTime dataFim,
        StatusCheckIn status
) {
    public DadosDetalhamentoCheckIn(CheckIn checkIn) {
        this(
                checkIn.getId(),
                checkIn.getFuncionario().getId(),
                checkIn.getFuncionario().getNome(),
                checkIn.getGerente().getId(),
                checkIn.getGerente().getNome(),
                checkIn.getData(),
                checkIn.getData().plusHours(1),
                checkIn.getStatus()
        );
    }
}