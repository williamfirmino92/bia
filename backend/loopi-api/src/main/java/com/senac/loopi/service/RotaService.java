package com.senac.loopi.service;

import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.rota.Rota;
import com.senac.loopi.repository.RotaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RotaService {
    private final RotaRepository rotaRepository;

    //Criar ou alterar rota
    @Transactional
    public Rota salvarRota(Rota rota){
        // Regra de Negócio: Limite de 3 loops por usuário
        if (rota.getId() == null && rota.getUsuario()!= null){
            long totalRotas = rotaRepository.countByUsuarioIdAndStatus(rota.getUsuario().getId(), StatusAtividade.ATIVO);
            if (totalRotas >= 3){
                throw new RuntimeException("Limite atingido: Você só pode ter até 3 rotas ativas ao mesmo tempo.");
            }
        }
        return rotaRepository.save(rota);
    }

    // metodo para listar as rotas do celular
    public List<Rota> listarRotasDoUsuario(Integer usuarioId) {
        return rotaRepository.findByUsuarioIdAndStatus(usuarioId, StatusAtividade.ATIVO);
    }

    //Listar rotas
    public Page<Rota> listarRotas(Pageable pageable){
        return rotaRepository.findByStatus(StatusAtividade.ATIVO, pageable);
    }

    // Procurar rotas pelo Id
    public Rota obterRotaPeloId(Integer id){
        return rotaRepository.findById(id).orElse(null);
    }

    //Soft delete
    @Transactional
    public void deletarRota(Integer id){
        Rota rota = obterRotaPeloId(id);
        if (rota != null){
            rota.setStatus(StatusAtividade.INATIVO);
            rotaRepository.save(rota);
        }
    }

    @Transactional
    public void iniciarViagem(Integer id) {
        Rota rota = obterRotaPeloId(id);
        rota.setEmAndamento(true);
        rota.setHoraInicio(LocalTime.now()); // Marca a hora que o usuário clicou no botão
        rotaRepository.save(rota);
    }

    @Transactional
    public void cancelarViagem(Integer id) {
        Rota rota = obterRotaPeloId(id);
        rota.setEmAndamento(false);
        rota.setHoraInicio(null); // Limpa o relógio
        rotaRepository.save(rota);
    }

    @Transactional
    public void registrarChegada(Integer id, LocalTime horaChegadaReal) {
        Rota rota = obterRotaPeloId(id);
        if (!rota.isEmAndamento() || rota.getHoraInicio() == null) {
            throw new RuntimeException("Erro: Não há viagem em andamento para esta rota.");
        }

        //Calcula quantos minutos a viagem durou
        long minutosGastos = java.time.Duration.between(rota.getHoraInicio(), horaChegadaReal).toMinutes();
        if (minutosGastos < 0) {
            minutosGastos += 24 * 60; // Corrige caso a viagem tenha cruzado a meia-noite
        }

        int totalAtual = rota.getQuantidadeViagens();
        int mediaAtual = rota.getTempoMedioMinutos();

        //Calcula a nova média: ((Média Antiga * Total Viagens) + Tempo Novo) / Total Viagens + 1
        int novaMedia = (int) (((mediaAtual * totalAtual) + minutosGastos) / (totalAtual + 1));

        // Atualiza tudo no banco e encerra a viagem
        rota.setTempoMedioMinutos(novaMedia);
        rota.setQuantidadeViagens(totalAtual + 1);
        rota.setEmAndamento(false);
        rota.setHoraInicio(null);

        rotaRepository.save(rota);
    }
}
