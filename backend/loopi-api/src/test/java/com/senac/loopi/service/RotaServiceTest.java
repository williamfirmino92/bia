package com.senac.loopi.service;

import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.rota.Coordenada;
import com.senac.loopi.model.rota.Rota;
import com.senac.loopi.repository.RotaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RotaServiceTest {

    @InjectMocks
    private RotaService rotaService;

    @Mock
    private RotaRepository rotaRepository;

    private Rota rotaAtiva;

    @BeforeEach
    void setUp() {
        // Preparando o mock antes de cada teste
        rotaAtiva = new Rota();
        rotaAtiva.setId(1);
        rotaAtiva.setApelido("Casa para o Trabalho");
        rotaAtiva.setOrigem("Rua A, Rio de Janeiro");
        rotaAtiva.setDestino("Rua B, Rio de Janeiro");

        // Usando a nova classe Coordenada com Floats
        rotaAtiva.setCoordenadaOrigem(new Coordenada(-43.18f, -22.90f));
        rotaAtiva.setCoordenadaDestino(new Coordenada(-43.20f, -22.92f));

        rotaAtiva.setStatus(StatusAtividade.ATIVO);
    }

    @Test
    @DisplayName("Deve salvar uma rota com sucesso e retornar os dados")
    void salvarRota_ComSucesso() {
        // Arrange (Preparar)
        when(rotaRepository.save(any(Rota.class))).thenReturn(rotaAtiva);

        // Act (Agir)
        Rota rotaSalva = rotaService.salvarRota(rotaAtiva);

        // Assert (Verificar)
        assertNotNull(rotaSalva);
        assertEquals("Casa para o Trabalho", rotaSalva.getApelido());
        verify(rotaRepository, times(1)).save(rotaAtiva);
    }

    @Test
    @DisplayName("Deve retornar uma página com rotas ativas")
    void listarRotas_DeveRetornarRotasAtivas() {
        // Arrange
        Pageable paginacao = PageRequest.of(0, 10);
        Page<Rota> paginaFalsa = new PageImpl<>(List.of(rotaAtiva));

        when(rotaRepository.findByStatus(StatusAtividade.ATIVO, paginacao)).thenReturn(paginaFalsa);

        // Act
        Page<Rota> resultado = rotaService.listarRotas(paginacao);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        assertEquals("Casa para o Trabalho", resultado.getContent().get(0).getApelido());
        verify(rotaRepository, times(1)).findByStatus(StatusAtividade.ATIVO, paginacao);
    }

    @Test
    @DisplayName("Deve retornar uma rota quando o ID existir")
    void obterRotaPeloId_QuandoExistir() {
        // Arrange
        when(rotaRepository.findById(1)).thenReturn(Optional.of(rotaAtiva));

        // Act
        Rota resultado = rotaService.obterRotaPeloId(1);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        verify(rotaRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Deve retornar null quando buscar por ID inexistente")
    void obterRotaPeloId_QuandoNaoExistir() {
        // Arrange
        when(rotaRepository.findById(99)).thenReturn(Optional.empty());

        // Act
        Rota resultado = rotaService.obterRotaPeloId(99);

        // Assert
        assertNull(resultado);
        verify(rotaRepository, times(1)).findById(99);
    }

    @Test
    @DisplayName("Deve mudar o status para INATIVO ao deletar (Soft Delete)")
    void deletarRota_DeveFazerSoftDelete() {
        // Arrange
        when(rotaRepository.findById(1)).thenReturn(Optional.of(rotaAtiva));

        // Act
        rotaService.deletarRota(1);

        // Assert
        assertEquals(StatusAtividade.INATIVO, rotaAtiva.getStatus()); // O status deve ter mudado
        verify(rotaRepository, times(1)).save(rotaAtiva);
    }

    @Test
    @DisplayName("Fluxo Ativo: Deve iniciar uma viagem com sucesso")
    void iniciarViagem_ComSucesso() {
        when(rotaRepository.findById(1)).thenReturn(Optional.of(rotaAtiva));

        rotaService.iniciarViagem(1);

        assertTrue(rotaAtiva.isEmAndamento()); // Garante que mudou para true
        assertNotNull(rotaAtiva.getHoraInicio()); // Garante que o relógio começou a rodar
        verify(rotaRepository, times(1)).save(rotaAtiva);
    }

    @Test
    @DisplayName("Fluxo Ativo: Deve cancelar uma viagem com sucesso")
    void cancelarViagem_ComSucesso() {
        rotaAtiva.setEmAndamento(true);
        rotaAtiva.setHoraInicio(LocalTime.now());
        when(rotaRepository.findById(1)).thenReturn(Optional.of(rotaAtiva));

        rotaService.cancelarViagem(1);

        assertFalse(rotaAtiva.isEmAndamento()); // Garante que cancelou
        assertNull(rotaAtiva.getHoraInicio()); // Garante que limpou o relógio
        verify(rotaRepository, times(1)).save(rotaAtiva);
    }

    @Test
    @DisplayName("Fluxo Ativo: Deve registrar chegada e calcular a media corretamente")
    void registrarChegada_ComSucesso() {
        // Preparando o cenário: O usuário tem 1 viagem passada que durou 20 minutos
        rotaAtiva.setEmAndamento(true);
        rotaAtiva.setHoraInicio(LocalTime.of(14, 0)); // Saiu de casa às 14:00 hoje
        rotaAtiva.setQuantidadeViagens(1);
        rotaAtiva.setTempoMedioMinutos(20);

        when(rotaRepository.findById(1)).thenReturn(Optional.of(rotaAtiva));

        // Ação: Ele aperta o botão "Cheguei" às 14:30 (Viagem de 30 minutos)
        rotaService.registrarChegada(1, LocalTime.of(14, 30));

        // Verificação: A nova média deve ser ((20 * 1) + 30) / 2 = 25 minutos.
        assertFalse(rotaAtiva.isEmAndamento());
        assertNull(rotaAtiva.getHoraInicio());
        assertEquals(2, rotaAtiva.getQuantidadeViagens()); // Subiu para 2 viagens
        assertEquals(25, rotaAtiva.getTempoMedioMinutos()); // A média exata é 25!
        verify(rotaRepository, times(1)).save(rotaAtiva);
    }
}