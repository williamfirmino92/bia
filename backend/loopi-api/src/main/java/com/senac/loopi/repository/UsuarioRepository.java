package com.senac.loopi.repository;

import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.usuario.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Page<Usuario> findByStatus(StatusAtividade status, Pageable pageable);

    Optional<Usuario> findByEmail(String email);
}
