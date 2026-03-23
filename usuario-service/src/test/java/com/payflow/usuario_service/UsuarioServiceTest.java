package com.payflow.usuario_service;

import com.payflow.usuario_service.model.Usuario;
import com.payflow.usuario_service.repository.UsuarioRepository;
import com.payflow.usuario_service.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.swing.text.html.Option;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest
{
    @Mock
    UsuarioRepository usuarioRepository;

    @InjectMocks
    UsuarioService usuarioService;

    private Usuario usuarioMock;

    @BeforeEach
    void setUp()
    {
        usuarioMock = new Usuario();
        usuarioMock.setId(1L);
        usuarioMock.setNombre("Juan Diego");
        usuarioMock.setEmail("diego@payflow.com");
        usuarioMock.setPassword("12345");
        usuarioMock.setRol(Usuario.Rol.ADMIN);
    }

    @Test
    void buscarPorId_debeBuscarUsuario_cuandoExiste()
    {
        // ====================== ARRANGE ===============================
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuarioMock));

        //ACT
        Optional<Usuario> resultado = usuarioService.buscarPorId(1L);

        //VERIFY -  ASSERT
        assertTrue(resultado.isPresent());


        assertEquals("diego@payflow.com", resultado.get().getEmail());

    }

    @Test
    void buscarPorId_debeRetornarVacio_cuandoNoExiste()
    {
        // ====================== ARRANGE ===============================
        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.empty());

        //Act
        Optional<Usuario> resultado = usuarioService.buscarPorId(2L);

        // Assert
        assertFalse(resultado.isPresent());
    }




}
