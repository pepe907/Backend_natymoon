package com.natymoo.backend.service;

import com.natymoo.backend.dto.ListaDeseosRequest;
import com.natymoo.backend.entity.ListaDeseos;
import com.natymoo.backend.entity.Producto;
import com.natymoo.backend.entity.Usuario;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.ListaDeseosRepository;
import com.natymoo.backend.repository.ProductoRepository;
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
class ListaDeseosServiceTest {

    @Mock
    private ListaDeseosRepository repository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ListaDeseosService service;

    @Test
    void deberiaAgregarProductoAListaDeseosCuandoUsuarioYProductoExisten() {
        Usuario usuario = Usuario.builder().id(1L).build();
        Producto producto = Producto.builder().id(2L).build();

        ListaDeseosRequest request = new ListaDeseosRequest();
        request.setUsuarioId(1L);
        request.setProductoId(2L);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(producto));
        when(repository.save(any(ListaDeseos.class))).thenAnswer(inv -> inv.getArgument(0));

        ListaDeseos creada = service.create(request);

        assertThat(creada.getUsuario().getId()).isEqualTo(1L);
        assertThat(creada.getProducto().getId()).isEqualTo(2L);
        verify(repository).save(any(ListaDeseos.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoItemListaDeseosNoExiste() {
        when(repository.findById(44L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(44L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}