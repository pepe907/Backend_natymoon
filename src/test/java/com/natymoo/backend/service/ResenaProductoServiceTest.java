package com.natymoo.backend.service;

import com.natymoo.backend.dto.ResenaProductoRequest;
import com.natymoo.backend.entity.Producto;
import com.natymoo.backend.entity.ResenaProducto;
import com.natymoo.backend.entity.Usuario;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.ProductoRepository;
import com.natymoo.backend.repository.ResenaProductoRepository;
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
class ResenaProductoServiceTest {

    @Mock
    private ResenaProductoRepository repository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ResenaProductoService service;

    @Test
    void deberiaCrearResenaCuandoNoExistePrevia() {
        Producto producto = Producto.builder().id(1L).build();
        Usuario usuario = Usuario.builder().id(2L).build();

        ResenaProductoRequest request = new ResenaProductoRequest();
        request.setProductoId(1L);
        request.setUsuarioId(2L);
        request.setCalificacion((short) 5);
        request.setComentario("Muy cómoda");

        when(repository.existsByProductoIdAndUsuarioId(1L, 2L)).thenReturn(false);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario));
        when(repository.save(any(ResenaProducto.class))).thenAnswer(inv -> inv.getArgument(0));

        ResenaProducto creada = service.create(request);

        assertThat(creada.getCalificacion()).isEqualTo((short) 5);
        assertThat(creada.getComentario()).isEqualTo("Muy cómoda");
        verify(repository).save(any(ResenaProducto.class));
    }

    @Test
    void deberiaLanzarExcepcionSiUsuarioYaResenoProducto() {
        ResenaProductoRequest request = new ResenaProductoRequest();
        request.setProductoId(1L);
        request.setUsuarioId(2L);

        when(repository.existsByProductoIdAndUsuarioId(1L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void deberiaLanzarExcepcionCuandoResenaNoExiste() {
        when(repository.findById(91L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(91L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}