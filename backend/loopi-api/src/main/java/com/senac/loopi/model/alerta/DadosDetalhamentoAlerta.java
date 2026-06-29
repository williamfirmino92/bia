package com.senac.loopi.model.alerta;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.senac.loopi.model.enums.StatusAtividade;

import java.time.LocalTime;

public record DadosDetalhamentoAlerta(
        Integer id,

        @JsonFormat(pattern = "HH:mm")
        LocalTime horarioChegada,

        String diasSemana,
        int antecedenciaMinutos,
        StatusAtividade status,
        Integer rotaId,

        @JsonFormat(pattern = "HH:mm")
        LocalTime horarioNotificacao
) {
    public DadosDetalhamentoAlerta(Alerta alerta){
        this(
                alerta.getId(),
                alerta.getHorarioChegada(),
                alerta.getDiasSemana(),
                alerta.getAntecedenciaMinutos(),
                alerta.getStatus(),
                alerta.getRota() != null ? alerta.getRota().getId() : null,
                alerta.getHorarioNotificacao()
        );
    }
}
