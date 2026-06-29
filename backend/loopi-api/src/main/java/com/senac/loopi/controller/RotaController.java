package com.senac.loopi.controller;

import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.rota.*;
import com.senac.loopi.model.usuario.Usuario;
import com.senac.loopi.service.RotaService;
import com.senac.loopi.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/rotas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RotaController {
    private final RotaService rotaService;
    private final UsuarioService usuarioService;

    // GET /api/rotas
    @GetMapping
    public ResponseEntity<Page<DadosDetalhamentoRota>> listarRotas(
            @PageableDefault(size = 10, sort = {"apelido"}) Pageable paginacao){
        Page<DadosDetalhamentoRota> page = rotaService.listarRotas(paginacao)
                .map(DadosDetalhamentoRota::new);

        return ResponseEntity.ok(page);
    }

    // GET /api/rotas/1
    @GetMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoRota> obterRotaPeloId(@PathVariable Integer id){
        Rota rota = rotaService.obterRotaPeloId(id);
        return ResponseEntity.ok(new DadosDetalhamentoRota(rota));
    }

    // GET /api/rotas/usuario/1
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<DadosDetalhamentoRota>> listarRotasPorUsuario(@PathVariable Integer usuarioId){
        List<DadosDetalhamentoRota> lista = rotaService.listarRotasDoUsuario(usuarioId)
                .stream()
                .map(DadosDetalhamentoRota::new)
                .toList();

        return ResponseEntity.ok(lista);
    }

    //POST /api/rotas
    @PostMapping
    public ResponseEntity<DadosDetalhamentoRota> adicionarRota(
            @RequestBody @Valid DadosCadastroRota dados,
            UriComponentsBuilder uriBulder){
        Rota novaRota = new Rota();
        novaRota.setApelido(dados.apelido());
        novaRota.setOrigem(dados.origem());
        novaRota.setDestino(dados.destino());
        novaRota.setCoordenadaOrigem(new Coordenada(dados.latitudeOrigem(), dados.longitudeOrigem()));
        novaRota.setCoordenadaDestino(new Coordenada(dados.latitudeDestino(), dados.longitudeDestino()));

        novaRota.setStatus(StatusAtividade.ATIVO); //Rota vai nascer ativa

        // Aqui buscamos o usuário real no banco antes de salvar
        Usuario dono = usuarioService.obterUsuarioPeloId(dados.usuarioId());
        novaRota.setUsuario(dono);

        Rota rotaSalva = rotaService.salvarRota(novaRota);
        URI uri = uriBulder.path("/api/rotas/{id}").buildAndExpand(rotaSalva.getId()).toUri();

        return ResponseEntity.created(uri).body(new DadosDetalhamentoRota(rotaSalva));
    }

    // PUT /api/rotas/1
    @PutMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoRota> atualizarRota(@PathVariable Integer id, @RequestBody @Valid DadosAtualizacaoRota dados){
        Rota rotaExistente = rotaService.obterRotaPeloId(id);

        rotaExistente.setApelido(dados.apelido());
        rotaExistente.setOrigem(dados.origem());
        rotaExistente.setDestino(dados.destino());
        rotaExistente.setCoordenadaOrigem(new Coordenada(dados.latitudeOrigem(), dados.longitudeOrigem()));
        rotaExistente.setCoordenadaDestino(new Coordenada(dados.latitudeDestino(), dados.longitudeDestino()));

        Rota rotaAtualizada = rotaService.salvarRota(rotaExistente);
        return ResponseEntity.ok(new DadosDetalhamentoRota(rotaAtualizada));
    }

    // PATCH /api/rotas/1/iniciar
    @PatchMapping("/{id}/iniciar")
    public ResponseEntity<Void> iniciarViagem(@PathVariable Integer id) {
        rotaService.iniciarViagem(id);
        return ResponseEntity.noContent().build();
    }

    // PATCH /api/rotas/1/cancelar
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelarViagem(@PathVariable Integer id) {
        rotaService.cancelarViagem(id);
        return ResponseEntity.noContent().build();
    }

    // PATCH /api/rotas/1/chegada
    @PatchMapping("/{id}/chegada")
    public ResponseEntity<Void> registrarChegada(
            @PathVariable Integer id,
            @RequestBody @Valid DadosRegistroChegada dados) {
        rotaService.registrarChegada(id, dados.horarioChegada());
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/rotas/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarRota(@PathVariable Integer id){
        rotaService.deletarRota(id);

        return ResponseEntity.noContent().build();
    }
}
