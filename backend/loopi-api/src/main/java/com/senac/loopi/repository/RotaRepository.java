package com.senac.loopi.repository;

import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.rota.Rota;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RotaRepository extends JpaRepository<Rota, Integer> {
    Page<Rota> findByStatus(StatusAtividade status, Pageable pageable);

    // Conta quantas rotas ativas o usuário tem
    long countByUsuarioIdAndStatus(Integer usuarioId, StatusAtividade status);

    // Busca todas as rotas ativas de um usuário específico
    List<Rota> findByUsuarioIdAndStatus(Integer usuarioId, StatusAtividade status);
}
