package com.senac.loopi.service;

import com.senac.loopi.model.rota.DadosRotaMapbox;
import com.senac.loopi.model.rota.DadosSugestaoEndereco;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeocodingServiceTest {

    @InjectMocks
    private GeocodingService geocodingService;

    @Mock
    private RestTemplate restTemplate; // Nossa internet de mentira!

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(geocodingService, "mapboxToken", "token_falso");
    }

    @Test
    @DisplayName("Deve obter coordenadas com sucesso a partir de um endereço")
    void obterCoordenadas_ComSucesso() {
        String jsonResposta = "{ \"features\": [ { \"center\": [-43.18, -22.90] } ] }";

        // A SOLUÇÃO DEFINITIVA: Passamos a URL e as variáveis exatas usando eq().
        // Sem curingas, o Mockito não tem como se confundir e deixar escapar pra internet!
        when(restTemplate.getForObject(
                eq("https://api.mapbox.com/geocoding/v5/mapbox.places/{endereco}.json?access_token={token}&limit=1"),
                eq(String.class),
                eq("Tijuca, Rio de Janeiro"),
                eq("token_falso")
        )).thenReturn(jsonResposta);

        float[] coords = geocodingService.obterCoordenadas("Tijuca, Rio de Janeiro");

        assertNotNull(coords);
        assertEquals(-22.90f, coords[0]);
        assertEquals(-43.18f, coords[1]);
    }

    @Test
    @DisplayName("Deve calcular tempo e distância com sucesso")
    void obterTempoEDistancia_ComSucesso() {
        String jsonResposta = "{ \"routes\": [ { \"distance\": 5000.0, \"duration\": 1800.0 } ] }";

        // Como o Mockito conseguiu entender esse formato nos testes 2 e 3, mantemos assim!
        when(restTemplate.getForObject(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn(jsonResposta);

        DadosRotaMapbox resultado = geocodingService.obterTempoEDistancia(-22.90, -43.18, -22.92, -43.20, "driving");

        assertNotNull(resultado);
        assertEquals(5000.0, resultado.distanciaMetros());
        assertEquals(1800.0, resultado.duracaoSegundos());
    }

    @Test
    @DisplayName("Deve buscar sugestões de endereço restritas ao RJ")
    void buscarSugestoesDeEndereco_ComSucesso() {
        String jsonResposta = "{ \"features\": [ { \"id\": \"1\", \"text\": \"Afonso Pena\", \"place_name\": \"Afonso Pena, Rio de Janeiro\" } ] }";

        when(restTemplate.getForObject(anyString(), eq(String.class), any(Object[].class)))
                .thenReturn(jsonResposta);

        List<DadosSugestaoEndereco> sugestoes = geocodingService.buscarSugestoesDeEndereco("Afonso Pena");

        assertNotNull(sugestoes);
        assertEquals(1, sugestoes.size());
        assertEquals("Afonso Pena", sugestoes.get(0).title());
    }
}