package com.seguradora.auditoria.service;

import com.seguradora.auditoria.dto.usuario.UsuarioRequest;
import com.seguradora.auditoria.dto.usuario.UsuarioResponse;
import com.seguradora.auditoria.entity.Usuario;
import com.seguradora.auditoria.entity.enums.PerfilUsuario;
import com.seguradora.auditoria.exception.BusinessException;
import com.seguradora.auditoria.exception.ResourceNotFoundException;
import com.seguradora.auditoria.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do UsuarioService")
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuario;
    private UsuarioRequest usuarioRequest;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("João Silva");
        usuario.setEmail("joao@email.com");
        usuario.setUsername("joao.silva");
        usuario.setPassword("encodedPassword");
        usuario.setPerfil(PerfilUsuario.BASIC);
        usuario.setAtivo(true);

        usuarioRequest = new UsuarioRequest();
        usuarioRequest.setNome("João Silva");
        usuarioRequest.setEmail("joao@email.com");
        usuarioRequest.setUsername("joao.silva");
        usuarioRequest.setPassword("123456");
        usuarioRequest.setPerfil(PerfilUsuario.BASIC);
    }

    @Test
    @DisplayName("Deve retornar todos os usuários")
    void deveRetornarTodosUsuarios() {
        // Arrange
        List<Usuario> usuarios = Arrays.asList(usuario);
        when(usuarioRepository.findAll()).thenReturn(usuarios);

        // Act
        List<UsuarioResponse> result = usuarioService.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(usuario.getNome(), result.get(0).getNome());
        verify(usuarioRepository).findAll();
    }

    @Test
    @DisplayName("Deve retornar usuário por ID")
    void deveRetornarUsuarioPorId() {
        // Arrange
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        // Act
        UsuarioResponse result = usuarioService.findById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(usuario.getNome(), result.getNome());
        assertEquals(usuario.getEmail(), result.getEmail());
        verify(usuarioRepository).findById(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção quando usuário não encontrado por ID")
    void deveLancarExcecaoQuandoUsuarioNaoEncontradoPorId() {
        // Arrange
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> usuarioService.findById(1L)
        );
        assertEquals("Usuário não encontrado com ID: 1", exception.getMessage());
    }

    @Test
    @DisplayName("Deve criar usuário com sucesso")
    void deveCriarUsuarioComSucesso() {
        // Arrange
        when(usuarioRepository.existsByUsername(anyString())).thenReturn(false);
        when(usuarioRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        // Act
        UsuarioResponse result = usuarioService.create(usuarioRequest);

        // Assert
        assertNotNull(result);
        assertEquals(usuarioRequest.getNome(), result.getNome());
        verify(usuarioRepository).existsByUsername(usuarioRequest.getUsername());
        verify(usuarioRepository).existsByEmail(usuarioRequest.getEmail());
        verify(passwordEncoder).encode(usuarioRequest.getPassword());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve lançar exceção quando username já existe")
    void deveLancarExcecaoQuandoUsernameJaExiste() {
        // Arrange
        when(usuarioRepository.existsByUsername(anyString())).thenReturn(true);

        // Act & Assert
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> usuarioService.create(usuarioRequest)
        );
        assertEquals("Username já está em uso: " + usuarioRequest.getUsername(), exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção quando email já existe")
    void deveLancarExcecaoQuandoEmailJaExiste() {
        // Arrange
        when(usuarioRepository.existsByUsername(anyString())).thenReturn(false);
        when(usuarioRepository.existsByEmail(anyString())).thenReturn(true);

        // Act & Assert
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> usuarioService.create(usuarioRequest)
        );
        assertEquals("Email já está em uso: " + usuarioRequest.getEmail(), exception.getMessage());
    }

    @Test
    @DisplayName("Deve atualizar usuário com sucesso")
    void deveAtualizarUsuarioComSucesso() {
        // Arrange
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByUsername(anyString())).thenReturn(false);
        when(usuarioRepository.existsByEmail(anyString())).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        usuarioRequest.setNome("João Silva Atualizado");

        // Act
        UsuarioResponse result = usuarioService.update(1L, usuarioRequest);

        // Assert
        assertNotNull(result);
        verify(usuarioRepository).findById(1L);
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve desativar usuário (soft delete)")
    void deveDesativarUsuario() {
        // Arrange
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        // Act
        usuarioService.delete(1L);

        // Assert
        verify(usuarioRepository).findById(1L);
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve ativar usuário")
    void deveAtivarUsuario() {
        // Arrange
        usuario.setAtivo(false);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        // Act
        usuarioService.activate(1L);

        // Assert
        verify(usuarioRepository).findById(1L);
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve alterar senha do usuário")
    void deveAlterarSenhaUsuario() {
        // Arrange
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.encode(anyString())).thenReturn("newEncodedPassword");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);

        // Act
        usuarioService.changePassword(1L, "newPassword123");

        // Assert
        verify(usuarioRepository).findById(1L);
        verify(passwordEncoder).encode("newPassword123");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve lançar exceção quando nova senha é inválida")
    void deveLancarExcecaoQuandoNovaSenhaInvalida() {
        // Arrange
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        // Act & Assert
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> usuarioService.changePassword(1L, "123")
        );
        assertEquals("Nova senha deve ter pelo menos 6 caracteres", exception.getMessage());
    }
}