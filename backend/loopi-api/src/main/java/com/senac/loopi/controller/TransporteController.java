package com.senac.loopi.controller;

import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.rota.Rota;
import com.senac.loopi.model.transporte.DadosAtualizacaoTransporte;
import com.senac.loopi.model.transporte.DadosCadastroTransporte;
import com.senac.loopi.model.transporte.DadosDetalhamentoTransporte;
import com.senac.loopi.model.transporte.Transporte;
import com.senac.loopi.service.RotaService;
import com.senac.loopi.service.TransporteService;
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
@RequestMapping("/api/transportes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TransporteController {
    private final TransporteService transporteService;
    private final RotaService rotaService;

    // GET /api/transportes
    @GetMapping
    public ResponseEntity<Page<DadosDetalhamentoTransporte>> listarTransporte(
            @PageableDefault(size = 10, sort = {"tipo"}) Pageable paginacao){
        Page<DadosDetalhamentoTransporte> page = transporteService.listarTransportes(paginacao)
                .map(DadosDetalhamentoTransporte::new);

        return ResponseEntity.ok(page);
    }

    // GET /api/transportes/1
    @GetMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoTransporte> obterTransportePeloId(@PathVariable Integer id){
        Transporte transporte = transporteService.obterTransportePeloId(id);
        return ResponseEntity.ok(new DadosDetalhamentoTransporte(transporte));
    }

    //POST /api/transportes
    @PostMapping
    public ResponseEntity<DadosDetalhamentoTransporte> adicionarTransporte(
            @RequestBody @Valid DadosCadastroTransporte dados,
            UriComponentsBuilder uriBulder){
        Transporte novoTransporte = new Transporte();
        novoTransporte.setTipo(dados.tipo());
        novoTransporte.setStatus(StatusAtividade.ATIVO); // Nasce ativo com Enum

        // Busca a rota no banco
        Rota rota = rotaService.obterRotaPeloId(dados.rotaId());
        if (rota == null) {
            throw new RuntimeException("Erro: Essa rota não existe no banco de dados!");
        }

        // Amarra ao transporte
        novoTransporte.setRota(rota);

        Transporte transporteSalvo = transporteService.salvarTransporte(novoTransporte);

        URI uri = uriBulder.path("/api/transportes/{id}").buildAndExpand(transporteSalvo.getId()).toUri();
        return ResponseEntity.created(uri).body(new DadosDetalhamentoTransporte(transporteSalvo));
    }

    // PUT /api/transportes/
    @PutMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoTransporte> atualizarTransporte(@PathVariable Integer id, @RequestBody @Valid DadosAtualizacaoTransporte dados){
        Transporte transporteExistente = transporteService.obterTransportePeloId(id);

        transporteExistente.setTipo(dados.tipo());

        Transporte transporteAtualizado = transporteService.salvarTransporte(transporteExistente);
        return ResponseEntity.ok(new DadosDetalhamentoTransporte(transporteAtualizado));
    }

    // DELETE /api/transportes/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarTransporte(@PathVariable Integer id){
        transporteService.deletarTransporte(id);

        return ResponseEntity.noContent().build();
    }
}
