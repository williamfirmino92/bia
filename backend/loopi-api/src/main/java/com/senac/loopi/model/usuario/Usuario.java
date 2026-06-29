package com.senac.loopi.model.usuario;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.rota.Rota;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "usuario")
@Getter
@Setter
public class Usuario implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usuario_id", nullable = false)
    private Integer id;

    @Column (name = "usuario_nome", nullable = false)
    private String nome;

    @Column(name = "usuario_email", nullable = false)
    private String email;

    @Column(name = "usuario_senha", nullable = false)
    private String senha;

    @Enumerated(EnumType.STRING)
    @Column(name = "usuario_status", nullable = false)
    private StatusAtividade status;

    @OneToMany(mappedBy = "usuario")
    @JsonIgnore
    private List<Rota> rotas;

    // MÉTODOS OBRIGATÓRIOS DO USERDETAILS (SPRING SECURITY)
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Todo usuário do Loopi terá o papel padrão de "ROLE_USER"
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return senha; // O Spring precisa saber qual é o campo da senha
    }

    @Override
    public String getUsername() {
        return email; // O Spring precisa saber qual é o campo de login (email)
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        // O usuário só pode logar se o status for ATIVO
        return this.status == StatusAtividade.ATIVO;
    }

}
