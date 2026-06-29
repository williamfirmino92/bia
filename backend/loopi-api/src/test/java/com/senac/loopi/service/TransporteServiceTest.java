package com.senac.loopi.service;

import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.rota.Rota;
import com.senac.loopi.model.transporte.Transporte;
import com.senac.loopi.repository.TransporteRepository;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransporteServiceTest {

    @InjectMocks
    private TransporteService transporteService;

    @Mock
    private TransporteRepository transporteRepository;

    private Transporte transporteAtivo;
    private Rota rotaMock;

    @BeforeEach
    void setUp() {
        rotaMock = new Rota();
        rotaMock.setId(1);

        transporteAtivo = new Transporte();
        transporteAtivo.setId(1);
        transporteAtivo.setTipo("Metrô");
        transporteAtivo.setStatus(StatusAtividade.ATIVO);
        transporteAtivo.setRota(rotaMock);
    }

    @Test
    @DisplayName("Deve salvar um transporte com sucesso")
    void salvarTransporte_ComSucesso() {
        when(transporteRepository.save(any(Transporte.class))).thenReturn(transporteAtivo);

        Transporte salvo = transporteService.salvarTransporte(transporteAtivo);

        assertNotNull(salvo);
        assertEquals("Metrô", salvo.getTipo());
        verify(transporteRepository, times(1)).save(transporteAtivo);
    }

    @Test
    @DisplayName("Deve retornar página de transportes ativos")
    void listarTransportes_DeveRetornarTransportesAtivos() {
        Pageable paginacao = PageRequest.of(0, 10);
        Page<Transporte> paginaFalsa = new PageImpl<>(List.of(transporteAtivo));

        when(transporteRepository.findByStatus(StatusAtividade.ATIVO, paginacao)).thenReturn(paginaFalsa);

        Page<Transporte> resultado = transporteService.listarTransportes(paginacao);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        verify(transporteRepository, times(1)).findByStatus(StatusAtividade.ATIVO, paginacao);
    }

    @Test
    @DisplayName("Deve inativar o transporte ao deletar (Soft Delete)")
    void deletarTransporte_DeveFazerSoftDelete() {
        when(transporteRepository.findById(1)).thenReturn(Optional.of(transporteAtivo));

        transporteService.deletarTransporte(1);

        assertEquals(StatusAtividade.INATIVO, transporteAtivo.getStatus());
        verify(transporteRepository, times(1)).save(transporteAtivo);
    }

    @Test
    @DisplayName("Deve buscar o primeiro transporte vinculado a uma rota")
    void obterTransportePelaRotaId_ComSucesso() {
        when(transporteRepository.findByRotaId(1)).thenReturn(List.of(transporteAtivo));

        Transporte resultado = transporteService.obterTransportePelaRotaId(1);

        assertNotNull(resultado);
        assertEquals("Metrô", resultado.getTipo());
        verify(transporteRepository, times(1)).findByRotaId(1);
    }

    // --- TESTES DO TRADUTOR DO MAPBOX ---

    @Test
    @DisplayName("Tradutor: Deve retornar 'walking' para variações de a pé")
    void traduzirTipoParaMapbox_DeveRetornarWalking() {
        assertEquals("walking", transporteService.traduzirTipoParaMapbox("a pé"));
        assertEquals("walking", transporteService.traduzirTipoParaMapbox("Andando"));
        assertEquals("walking", transporteService.traduzirTipoParaMapbox(" CAMINHADA "));
    }

    @Test
    @DisplayName("Tradutor: Deve retornar 'cycling' para variações de bicicleta")
    void traduzirTipoParaMapbox_DeveRetornarCycling() {
        assertEquals("cycling", transporteService.traduzirTipoParaMapbox("Bicicleta"));
        assertEquals("cycling", transporteService.traduzirTipoParaMapbox("bike "));
    }

    @Test
    @DisplayName("Tradutor: Deve retornar 'driving' para veículos ou nulos")
    void traduzirTipoParaMapbox_DeveRetornarDriving() {
        assertEquals("driving", transporteService.traduzirTipoParaMapbox("Carro"));
        assertEquals("driving", transporteService.traduzirTipoParaMapbox("Uber"));
        assertEquals("driving", transporteService.traduzirTipoParaMapbox("Ônibus"));
        assertEquals("driving", transporteService.traduzirTipoParaMapbox(null));
    }
}