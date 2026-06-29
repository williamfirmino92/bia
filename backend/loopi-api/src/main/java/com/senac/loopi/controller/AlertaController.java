package com.senac.loopi.controller;

import com.senac.loopi.model.alerta.Alerta;
import com.senac.loopi.model.alerta.DadosAtualizacaoAlerta;
import com.senac.loopi.model.alerta.DadosCadastroAlerta;
import com.senac.loopi.model.alerta.DadosDetalhamentoAlerta;
import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.rota.DadosRotaMapbox;
import com.senac.loopi.model.rota.Rota;
import com.senac.loopi.model.transporte.Transporte;
import com.senac.loopi.service.AlertaService;
import com.senac.loopi.service.GeocodingService;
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
import java.time.LocalDateTime;
import java.time.LocalTime;


@RestController
@RequestMapping(value = "/api/alertas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AlertaController {
    private final AlertaService alertaService;
    private final RotaService rotaService; // Precisamos para achar a rota do alerta
    private final GeocodingService geocodingService;
    private final TransporteService transporteService;

    // GET /api/alertas
    @GetMapping
    public ResponseEntity<Page<DadosDetalhamentoAlerta>> listarAlertas(
            @PageableDefault(size = 10, sort = {"horarioChegada"}) Pageable paginacao){
        Page<DadosDetalhamentoAlerta> page = alertaService.listarAlertas(paginacao)
                .map(DadosDetalhamentoAlerta::new);

        return ResponseEntity.ok(page);
    }

    // GET /api/alertas/1
    @GetMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoAlerta> obterAlertaPeloId(@PathVariable Integer id){
        Alerta alerta = alertaService.obterAlertaPeloId(id);
        return ResponseEntity.ok(new DadosDetalhamentoAlerta(alerta));
    }

    //POST /api/alertas
    @PostMapping
    public ResponseEntity<DadosDetalhamentoAlerta> adicionarAlerta(
            @RequestBody @Valid DadosCadastroAlerta dados,
            UriComponentsBuilder uriBulder){
        // Busca a rota no banco de dados
        Rota rota = rotaService.obterRotaPeloId(dados.rotaId());
        if (rota == null) {
            throw new RuntimeException("Rota não encontrada!");
        }

        // Busca o transporte e traduz
        Transporte transporteDaRota = transporteService.obterTransportePelaRotaId(rota.getId());
        String perfilMapbox = "driving"; // Valor padrão caso não tenha transporte

        if (transporteDaRota != null) {
            perfilMapbox = transporteService.traduzirTipoParaMapbox(transporteDaRota.getTipo());
        }

        // Pergunta pro Mapbox passando o perfil traduzido ("walking", "cycling", etc)
        DadosRotaMapbox mapboxInfo = geocodingService.obterTempoEDistancia(
                rota.getCoordenadaOrigem().getLatitude(),
                rota.getCoordenadaOrigem().getLongitude(),
                rota.getCoordenadaDestino().getLatitude(),
                rota.getCoordenadaDestino().getLongitude(),
                perfilMapbox
        );

        // Monta o Alerta base
        Alerta novoAlerta = new Alerta();
        novoAlerta.setHorarioChegada(dados.horarioChegada());
        novoAlerta.setDiasSemana(dados.diasSemana());
        novoAlerta.setAntecedenciaMinutos(dados.antecedenciaMinutos());
        novoAlerta.setStatus(StatusAtividade.ATIVO);
        novoAlerta.setRota(rota);

        // Calcula a hora exata do despertador e salva no objeto
        if (mapboxInfo != null) {
            LocalTime horaCalculada = alertaService.calcularHoraDaNotificacao(novoAlerta, mapboxInfo.duracaoSegundos());
            novoAlerta.setHorarioNotificacao(horaCalculada);
        }

        Alerta alertaSalvo = alertaService.salvarAlerta(novoAlerta);
        URI uri= uriBulder.path("/api/alertas/{id}").buildAndExpand(alertaSalvo.getId()).toUri();

        return ResponseEntity.created(uri).body(new DadosDetalhamentoAlerta(alertaSalvo));
    }

    // PUT /api/alertas/1
    @PutMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoAlerta> atualizarAlerta(@PathVariable Integer id, @RequestBody @Valid DadosAtualizacaoAlerta dados){

        Alerta alertaExistente = alertaService.obterAlertaPeloId(id);
        alertaExistente.setHorarioChegada(dados.horarioChegada());
        alertaExistente.setDiasSemana(dados.diasSemana());
        alertaExistente.setAntecedenciaMinutos(dados.antecedenciaMinutos());

        Alerta alertaAtualizado = alertaService.salvarAlerta(alertaExistente);
        return ResponseEntity.ok(new DadosDetalhamentoAlerta(alertaAtualizado));
    }

    // DELETE /api/alertas/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarAlerta(@PathVariable Integer id){
        alertaService.deletarAlerta(id);

        return ResponseEntity.noContent().build();
    }
}
