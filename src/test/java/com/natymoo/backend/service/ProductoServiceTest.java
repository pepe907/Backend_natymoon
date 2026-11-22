package com.natymoo.backend.service;

import com.natymoo.backend.dto.ProductoRequest;
import com.natymoo.backend.entity.Categoria;
import com.natymoo.backend.entity.Producto;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.CategoriaRepository;
import com.natymoo.backend.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void deberiaRetornarProductoCuandoExistePorId() {
        Producto producto = Producto.builder()
                .id(1L)
                .nombre("Pijama Ositos")
                .precioBase(new BigDecimal("89900"))
                .activo(true)
                .build();
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        Producto resultado = productoService.findById(1L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Pijama Ositos");
        verify(productoRepository, times(1)).findById(1L);
    }

    @Test
    void deberiaLanzarExcepcionCuandoProductoNoExistePorId() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
        verify(productoRepository, times(1)).findById(99L);
    }

    @Test
    void deberiaCrearProductoCuandoCategoriaExiste() {
        Categoria categoria = Categoria.builder()
                .id(1L)
                .nombre("Pijamas")
                .activo(true)
                .build();

        ProductoRequest request = new ProductoRequest();
        request.setCategoriaId(1L);
        request.setNombre("Pijama Algodón");
        request.setPrecioBase(new BigDecimal("75000"));

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Producto creado = productoService.create(request);

        assertThat(creado.getNombre()).isEqualTo("Pijama Algodón");
        assertThat(creado.getCategoria().getNombre()).isEqualTo("Pijamas");
        assertThat(creado.getActivo()).isTrue();
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    @Test
    void deberiaLanzarExcepcionAlCrearProductoSiCategoriaNoExiste() {
        ProductoRequest request = new ProductoRequest();
        request.setCategoriaId(404L);
        request.setNombre("Pijama Inválida");

        when(categoriaRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Categoria no encontrada");
        verify(productoRepository, never()).save(any());
    }
}