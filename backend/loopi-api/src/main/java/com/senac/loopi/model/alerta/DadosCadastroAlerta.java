package com.senac.loopi.model.alerta;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record DadosCadastroAlerta(
        @JsonFormat(pattern = "HH:mm")
        @NotNull
        LocalTime horarioChegada,

        @NotBlank
        String diasSemana,

        @NotNull
        int antecedenciaMinutos,

        @NotNull
        Integer rotaId // Para sabermos a qual rota este alerta pertence
) {
}
