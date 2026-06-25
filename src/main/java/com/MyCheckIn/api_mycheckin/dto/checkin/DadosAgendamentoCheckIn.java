package com.MyCheckIn.api_mycheckin.dto.checkin;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record DadosAgendamentoCheckIn(
        @NotNull Integer gerenteId,
        @NotNull @Future LocalDateTime data
) {
}