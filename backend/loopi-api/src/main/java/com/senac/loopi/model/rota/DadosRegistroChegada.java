package com.senac.loopi.model.rota;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record DadosRegistroChegada(
        @NotNull
        @JsonFormat(pattern = "HH:mm")
        LocalTime horarioChegada
) {
}