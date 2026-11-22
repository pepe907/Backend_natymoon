package com.natymoo.backend.service;

import com.natymoo.backend.dto.CarritoCompraRequest;
import com.natymoo.backend.entity.CarritoCompra;
import com.natymoo.backend.entity.EstadoCarrito;
import com.natymoo.backend.entity.Usuario;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.CarritoCompraRepository;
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
class CarritoCompraServiceTest {

    @Mock
    private CarritoCompraRepository carritoCompraRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CarritoCompraService carritoCompraService;

    @Test
    void deberiaCrearCarritoActivoCuandoUsuarioExiste() {
        Usuario usuario = Usuario.builder().id(2L).email("comprador@test.com").build();
        CarritoCompraRequest request = new CarritoCompraRequest();
        request.setUsuarioId(2L);

        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario));
        when(carritoCompraRepository.save(any(CarritoCompra.class))).thenAnswer(inv -> inv.getArgument(0));

        CarritoCompra creado = carritoCompraService.create(request);

        assertThat(creado.getUsuario().getId()).isEqualTo(2L);
        assertThat(creado.getEstado()).isEqualTo(EstadoCarrito.ACTIVO);
        verify(carritoCompraRepository, times(1)).save(any(CarritoCompra.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoUsuarioNoExisteAlCrearCarrito() {
        CarritoCompraRequest request = new CarritoCompraRequest();
        request.setUsuarioId(999L);

        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carritoCompraService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Usuario no encontrado");
    }
}