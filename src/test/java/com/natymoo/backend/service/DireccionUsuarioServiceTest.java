package com.natymoo.backend.service;

import com.natymoo.backend.dto.DireccionUsuarioRequest;
import com.natymoo.backend.entity.DireccionUsuario;
import com.natymoo.backend.entity.Usuario;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.DireccionUsuarioRepository;
import com.natymoo.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DireccionUsuarioServiceTest {

    @Mock
    private DireccionUsuarioRepository repository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private DireccionUsuarioService service;

    @Test
    void deberiaCrearDireccionCuandoUsuarioExiste() {
        Usuario usuario = Usuario.builder().id(1L).build();
        DireccionUsuarioRequest request = new DireccionUsuarioRequest();
        request.setUsuarioId(1L);
        request.setDestinatario("Agustin Cabezas");
        request.setCalle("Calle 123");
        request.setCiudad("Bogotá");
        request.setPais("Colombia");
        request.setEsPrincipal(true);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(repository.save(any(DireccionUsuario.class))).thenAnswer(inv -> inv.getArgument(0));

        DireccionUsuario creada = service.create(request);

        assertThat(creada.getCiudad()).isEqualTo("Bogotá");
        assertThat(creada.getEsPrincipal()).isTrue();
        verify(repository).save(any(DireccionUsuario.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoDireccionNoExiste() {
        when(repository.findById(33L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(33L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}