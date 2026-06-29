package com.senac.loopi.controller;

import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.usuario.DadosAtualizacaoUsuario;
import com.senac.loopi.model.usuario.DadosCadastroUsuario;
import com.senac.loopi.model.usuario.DadosDetalhamentoUsuario;
import com.senac.loopi.model.usuario.Usuario;
import com.senac.loopi.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.net.URI;


@RestController
@RequestMapping(value = "/api/usuarios")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UsuarioController {
    private final PasswordEncoder passwordEncoder;
    private final UsuarioService usuarioService;

    // GET /api/usuarios
    @GetMapping
    public ResponseEntity<Page<DadosDetalhamentoUsuario>> listarUsuarios(
            @PageableDefault(size = 10, sort = {"nome"}) Pageable paginacao){
        Page<DadosDetalhamentoUsuario> page = usuarioService.listarUsuarios(paginacao)
                .map(DadosDetalhamentoUsuario::new);

        return ResponseEntity.ok(page);
    }

    // GET /api/usuarios/1
    @GetMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoUsuario> obterUsuarioPeloId(@PathVariable Integer id){
        Usuario usuario = usuarioService.obterUsuarioPeloId(id);

        return ResponseEntity.ok(new DadosDetalhamentoUsuario(usuario));
    }

    //POST /api/usuarios
    @PostMapping
    public ResponseEntity<DadosDetalhamentoUsuario> adicionarUsuario(
            @RequestBody @Valid DadosCadastroUsuario dados,
            UriComponentsBuilder uriBulder){

        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(dados.nome());
        novoUsuario.setEmail(dados.email());
        novoUsuario.setSenha(passwordEncoder.encode(dados.senha()));
        novoUsuario.setStatus(StatusAtividade.ATIVO); // Todo usuário novo nasce com status 1 (Ativo)

        Usuario usuarioSalvo = usuarioService.salvarUsuario(novoUsuario);
        DadosDetalhamentoUsuario dto = new DadosDetalhamentoUsuario(usuarioSalvo);

        URI uri = uriBulder.path("/api/usuarios/{id}").buildAndExpand(usuarioSalvo.getId()).toUri();

        return ResponseEntity.created(uri).body(new DadosDetalhamentoUsuario(usuarioSalvo));
    }

    // PUT /api/usuarios/1
    @PutMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoUsuario> atualizarUsuario
    (@PathVariable Integer id, @RequestBody DadosAtualizacaoUsuario dados){
        // Busca no banco o usuário que já existe pelo ID
        Usuario usuarioExistente = usuarioService.obterUsuarioPeloId(id);

        // dados novos que vieram do DTO
        usuarioExistente.setNome(dados.nome());
        usuarioExistente.setEmail(dados.email());
        usuarioExistente.setSenha(dados.senha());
        // Obs: a gente NÃO mexe no status nem no ID. Eles continuam intactos no banco!

        //Mandamos salvar essa atualização
        Usuario usuarioAtualizado = usuarioService.salvarUsuario(usuarioExistente);

        //Devolvemos os dados para a tela usando nosso filtro que esconde a senha
        return ResponseEntity.ok(new DadosDetalhamentoUsuario(usuarioAtualizado));

    }

    // DELETE /api/usuarios/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarUsuario(@PathVariable Integer id){
        usuarioService.deletarUsuario(id);

        // Devolvemos status 204 (Sucesso e sem conteúdo)
        return ResponseEntity.noContent().build();
    }
}
