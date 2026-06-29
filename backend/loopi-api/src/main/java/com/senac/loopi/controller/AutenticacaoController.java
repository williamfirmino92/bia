package com.senac.loopi.controller;

import com.senac.loopi.config.JwtUtil;
import com.senac.loopi.model.usuario.Usuario;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AutenticacaoController {

    private final AuthenticationManager manager;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity efetuarLogin(@RequestBody @Valid DadosAutenticacao dados) {
        // Tenta autenticar
        var authenticationToken = new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());
        Authentication authentication = manager.authenticate(authenticationToken);

        // Se a senha estiver certa, ele passa pra cá e pega o usuário logado
        Usuario usuarioLogado = (Usuario) authentication.getPrincipal();

        // Manda fabricar o crachá
        String tokenJWT = jwtUtil.gerarToken(usuarioLogado.getEmail());

        // Devolve o token e os dados essenciais para o React Native usar nas telas
        return ResponseEntity.ok(new DadosTokenJWT(tokenJWT, usuarioLogado.getId(), usuarioLogado.getNome(), usuarioLogado.getEmail()));
    }
}

// Pequenos DTOs internos para organizar a entrada e a saída do login
record DadosAutenticacao(String email, String senha) {}
record DadosTokenJWT(String token, Integer id, String nome, String email) {}