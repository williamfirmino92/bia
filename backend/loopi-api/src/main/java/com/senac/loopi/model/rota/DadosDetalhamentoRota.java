package com.senac.loopi.model.rota;

import com.senac.loopi.model.enums.StatusAtividade;

public record DadosDetalhamentoRota(
        Integer id,
        String apelido,
        String origem,
        String destino,
        Float latitudeOrigem,
        Float longitudeOrigem,
        Float latitudeDestino,
        Float longitudeDestino,
        StatusAtividade status,
        Integer usuarioId
) {
    public DadosDetalhamentoRota(Rota rota){
        this(
                rota.getId(),
                rota.getApelido(),
                rota.getOrigem(),
                rota.getDestino(),
                rota.getCoordenadaOrigem() != null ? rota.getCoordenadaOrigem().getLatitude() : null,
                rota.getCoordenadaOrigem() != null ? rota.getCoordenadaOrigem().getLongitude() : null,
                rota.getCoordenadaDestino() != null ? rota.getCoordenadaDestino().getLatitude() : null,
                rota.getCoordenadaDestino() != null ? rota.getCoordenadaDestino().getLongitude() : null,
                rota.getStatus(),
                rota.getUsuario() != null ? rota.getUsuario().getId() : null
        );
    }

}
