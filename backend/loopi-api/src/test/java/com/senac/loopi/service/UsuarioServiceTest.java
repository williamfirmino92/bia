package com.senac.loopi.service;

import com.senac.loopi.model.enums.StatusAtividade;
import com.senac.loopi.model.usuario.Usuario;
import com.senac.loopi.repository.UsuarioRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void deveSalvarUsuarioComSucesso() {
        Usuario usuarioParaSalvar = new Usuario();
        usuarioParaSalvar.setNome("Bia Fraga");

        Usuario usuarioSalvoMock = new Usuario();
        usuarioSalvoMock.setId(1);
        usuarioSalvoMock.setNome("Bia Fraga");

        when(usuarioRepository.save(usuarioParaSalvar)).thenReturn(usuarioSalvoMock);

        Usuario resultado = usuarioService.salvarUsuario(usuarioParaSalvar);

        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        verify(usuarioRepository, times(1)).save(usuarioParaSalvar);
    }

    @Test
    void deveObterUsuarioPorIdComSucesso() {
        Usuario usuarioMock = new Usuario();
        usuarioMock.setId(1);
        usuarioMock.setNome("Bia Fraga");

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuarioMock));

        Usuario resultado = usuarioService.obterUsuarioPeloId(1);

        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        verify(usuarioRepository, times(1)).findById(1);
    }

    @Test
    void deveRetornarNuloQuandoUsuarioNaoExistir() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());

        Usuario resultado = usuarioService.obterUsuarioPeloId(99);

        assertNull(resultado);
        verify(usuarioRepository, times(1)).findById(99);
    }

    @Test
    void deveListarUsuariosAtivosComPaginacao() {
        // 1. Arrange
        Usuario u1 = new Usuario();
        u1.setId(1);
        u1.setNome("Bia");

        Usuario u2 = new Usuario();
        u2.setId(2);
        u2.setNome("Vitor Hugo");

        Pageable paginacaoMock = PageRequest.of(0, 10);
        Page<Usuario> paginaFalsa = new PageImpl<>(List.of(u1, u2));

        when(usuarioRepository.findByStatus(StatusAtividade.ATIVO, paginacaoMock)).thenReturn(paginaFalsa);

        // 2. Act
        Page<Usuario> resultado = usuarioService.listarUsuarios(paginacaoMock);

        // 3. Assert
        assertNotNull(resultado);
        assertEquals(2, resultado.getTotalElements());
        assertEquals("Bia", resultado.getContent().get(0).getNome());

        verify(usuarioRepository, times(1)).findByStatus(StatusAtividade.ATIVO, paginacaoMock);
    }

    @Test
    void deveDeletarUsuarioComSucesso() {
        // 1. Arrange
        Usuario usuarioMock = new Usuario();
        usuarioMock.setId(1);
        usuarioMock.setStatus(StatusAtividade.ATIVO); // Começa ativo

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuarioMock));

        // 2. Act
        usuarioService.deletarUsuario(1);

        // 3. Assert
        assertEquals(StatusAtividade.INATIVO, usuarioMock.getStatus()); // Verifica se mudou para INATIVO

        verify(usuarioRepository, times(1)).findById(1);
        verify(usuarioRepository, times(1)).save(usuarioMock);
    }
}