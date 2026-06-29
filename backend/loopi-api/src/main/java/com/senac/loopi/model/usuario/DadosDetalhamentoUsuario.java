package com.senac.loopi.model.usuario;

import com.senac.loopi.model.enums.StatusAtividade;

public record DadosDetalhamentoUsuario(
        Integer id,
        String nome,
        String email,
        StatusAtividade status
) {
    public DadosDetalhamentoUsuario(Usuario usuario){
        this(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getStatus());
    }
}
