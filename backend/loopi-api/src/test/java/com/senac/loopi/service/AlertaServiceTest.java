package com.senac.loopi.service;

import com.senac.loopi.model.alerta.Alerta;
import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.rota.Rota;
import com.senac.loopi.repository.AlertaRepository;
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
class AlertaServiceTest {

    @InjectMocks
    private AlertaService alertaService;

    @Mock
    private AlertaRepository alertaRepository;

    private Alerta alertaAtivo;
    private Rota rotaMock;

    @BeforeEach
    void setUp() {
        rotaMock = new Rota();
        rotaMock.setId(1);

        alertaAtivo = new Alerta();
        alertaAtivo.setId(1);
        alertaAtivo.setHorarioChegada(LocalTime.of(8, 0)); // Chegada às 08:00 (Apenas a hora!)
        alertaAtivo.setDiasSemana("Seg, Ter, Qua");
        alertaAtivo.setAntecedenciaMinutos(15);
        alertaAtivo.setStatus(StatusAtividade.ATIVO);
        alertaAtivo.setRota(rotaMock);
    }

    @Test
    @DisplayName("Deve salvar um alerta com sucesso")
    void salvarAlerta_ComSucesso() {
        when(alertaRepository.save(any(Alerta.class))).thenReturn(alertaAtivo);

        Alerta salvo = alertaService.salvarAlerta(alertaAtivo);

        assertNotNull(salvo);
        assertEquals(15, salvo.getAntecedenciaMinutos());
        verify(alertaRepository, times(1)).save(alertaAtivo);
    }

    @Test
    @DisplayName("Deve retornar página de alertas ativos")
    void listarAlertas_DeveRetornarAlertasAtivos() {
        Pageable paginacao = PageRequest.of(0, 10);
        Page<Alerta> paginaFalsa = new PageImpl<>(List.of(alertaAtivo));

        when(alertaRepository.findByStatus(StatusAtividade.ATIVO, paginacao)).thenReturn(paginaFalsa);

        Page<Alerta> resultado = alertaService.listarAlertas(paginacao);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        verify(alertaRepository, times(1)).findByStatus(StatusAtividade.ATIVO, paginacao);
    }

    @Test
    @DisplayName("Deve inativar o alerta ao deletar (Soft Delete)")
    void deletarAlerta_DeveFazerSoftDelete() {
        when(alertaRepository.findById(1)).thenReturn(Optional.of(alertaAtivo));

        alertaService.deletarAlerta(1);

        assertEquals(StatusAtividade.INATIVO, alertaAtivo.getStatus());
        verify(alertaRepository, times(1)).save(alertaAtivo);
    }

    @Test
    @DisplayName("Deve calcular a hora exata da notificação corretamente")
    void calcularHoraDaNotificacao_ComSucesso() {
        double segundosViagemMapbox = 1800.0;

        LocalTime horaCalculada = alertaService.calcularHoraDaNotificacao(alertaAtivo, segundosViagemMapbox);

        assertNotNull(horaCalculada);
        assertEquals(7, horaCalculada.getHour());
        assertEquals(15, horaCalculada.getMinute());
    }
}