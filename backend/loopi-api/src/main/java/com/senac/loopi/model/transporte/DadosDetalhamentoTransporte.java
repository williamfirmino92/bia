package com.senac.loopi.model.transporte;

import com.senac.loopi.model.enums.StatusAtividade;

public record DadosDetalhamentoTransporte(
        Integer id,
        String tipo,
        StatusAtividade status,
        Integer rotaId
) {
    public DadosDetalhamentoTransporte(Transporte transporte){
        this(
                transporte.getId(),
                transporte.getTipo(),
                transporte.getStatus(),
                transporte.getRota().getId());
    }
}
