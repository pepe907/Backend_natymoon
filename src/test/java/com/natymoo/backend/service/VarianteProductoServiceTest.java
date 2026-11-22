package com.natymoo.backend.service;

import com.natymoo.backend.dto.VarianteProductoRequest;
import com.natymoo.backend.entity.Producto;
import com.natymoo.backend.entity.VarianteProducto;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.ProductoRepository;
import com.natymoo.backend.repository.VarianteProductoRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VarianteProductoServiceTest {

    @Mock
    private VarianteProductoRepository repository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VarianteProductoService service;

    @Test
    void deberiaCrearVarianteConValoresPorDefectoCuandoProductoExiste() {
        Producto producto = Producto.builder().id(1L).build();
        VarianteProductoRequest request = new VarianteProductoRequest();
        request.setProductoId(1L);
        request.setSku("PIJ-M-ROSA");
        request.setTalla("M");
        request.setColor("Rosa");

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(repository.save(any(VarianteProducto.class))).thenAnswer(inv -> inv.getArgument(0));

        VarianteProducto creada = service.create(request);

        assertThat(creada.getSku()).isEqualTo("PIJ-M-ROSA");
        assertThat(creada.getStock()).isZero();
        assertThat(creada.getPrecioAdicional()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(creada.getActivo()).isTrue();
        verify(repository).save(any(VarianteProducto.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoVarianteNoExiste() {
        when(repository.findById(85L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(85L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}