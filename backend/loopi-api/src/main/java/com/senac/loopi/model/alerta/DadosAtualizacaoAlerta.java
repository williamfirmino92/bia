package com.senac.loopi.model.alerta;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record DadosAtualizacaoAlerta(
       @JsonFormat(pattern = "HH:mm")
       LocalTime horarioChegada,

        String diasSemana,

        int antecedenciaMinutos
) {
}
