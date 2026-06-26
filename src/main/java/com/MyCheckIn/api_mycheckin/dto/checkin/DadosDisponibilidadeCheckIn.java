package com.MyCheckIn.api_mycheckin.dto.checkin;

import java.util.List;

public record DadosDisponibilidadeCheckIn(
        List<String> horariosDisponiveis
) {
}