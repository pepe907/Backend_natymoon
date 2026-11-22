package com.natymoo.backend.service;

import com.natymoo.backend.dto.NovedadRequest;
import com.natymoo.backend.entity.Novedad;
import com.natymoo.backend.entity.OrdenCompra;
import com.natymoo.backend.entity.Usuario;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.NovedadRepository;
import com.natymoo.backend.repository.OrdenCompraRepository;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NovedadServiceTest {

    @Mock
    private NovedadRepository novedadRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private OrdenCompraRepository ordenCompraRepository;

    @InjectMocks
    private NovedadService novedadService;

    @Test
    void deberiaCrearNovedadCuandoUsuarioYOrdenExisten() {
        Usuario usuario = Usuario.builder().id(1L).email("cliente@test.com").build();
        OrdenCompra orden = OrdenCompra.builder().id(10L).build();

        NovedadRequest request = new NovedadRequest();
        request.setUsuarioId(1L);
        request.setOrdenId(10L);
        request.setAsunto("Talla incorrecta");
        request.setDescripcion("Llegó talla S y pedí M");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(ordenCompraRepository.findById(10L)).thenReturn(Optional.of(orden));
        when(novedadRepository.save(any(Novedad.class))).thenAnswer(inv -> inv.getArgument(0));

        Novedad creada = novedadService.create(request);

        assertThat(creada.getAsunto()).isEqualTo("Talla incorrecta");
        assertThat(creada.getUsuario().getId()).isEqualTo(1L);
        assertThat(creada.getOrden().getId()).isEqualTo(10L);
        verify(novedadRepository, times(1)).save(any(Novedad.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoNovedadNoExistePorId() {
        when(novedadRepository.findById(777L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> novedadService.findById(777L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("777");
    }
}