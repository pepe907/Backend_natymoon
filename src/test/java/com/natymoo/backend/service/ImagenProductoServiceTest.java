package com.natymoo.backend.service;

import com.natymoo.backend.dto.ImagenProductoRequest;
import com.natymoo.backend.entity.ImagenProducto;
import com.natymoo.backend.entity.Producto;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.ImagenProductoRepository;
import com.natymoo.backend.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImagenProductoServiceTest {

    @Mock
    private ImagenProductoRepository repository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ImagenProductoService service;

    @Test
    void deberiaCrearImagenPrincipalYDesmarcarAnteriores() {
        Producto producto = Producto.builder().id(1L).build();
        ImagenProducto anterior = ImagenProducto.builder().id(10L).producto(producto).esPrincipal(true).build();

        ImagenProductoRequest request = new ImagenProductoRequest();
        request.setProductoId(1L);
        request.setUrl("https://cdn.ejemplo.com/pijama.jpg");
        request.setOrden(1);
        request.setEsPrincipal(true);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(repository.findByProductoId(1L)).thenReturn(List.of(anterior));
        when(repository.save(any(ImagenProducto.class))).thenAnswer(inv -> inv.getArgument(0));

        ImagenProducto creada = service.create(request);

        assertThat(anterior.getEsPrincipal()).isFalse();
        assertThat(creada.getEsPrincipal()).isTrue();
        assertThat(creada.getUrl()).isEqualTo("https://cdn.ejemplo.com/pijama.jpg");
        verify(repository).save(creada);
    }

    @Test
    void deberiaLanzarExcepcionCuandoImagenNoExiste() {
        when(repository.findById(60L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(60L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}