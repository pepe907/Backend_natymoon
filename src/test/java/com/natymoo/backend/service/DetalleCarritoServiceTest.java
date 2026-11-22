package com.natymoo.backend.service;

import com.natymoo.backend.dto.DetalleCarritoRequest;
import com.natymoo.backend.entity.CarritoCompra;
import com.natymoo.backend.entity.DetalleCarrito;
import com.natymoo.backend.entity.VarianteProducto;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.CarritoCompraRepository;
import com.natymoo.backend.repository.DetalleCarritoRepository;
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
class DetalleCarritoServiceTest {

    @Mock
    private DetalleCarritoRepository repository;

    @Mock
    private CarritoCompraRepository carritoCompraRepository;

    @Mock
    private VarianteProductoRepository varianteProductoRepository;

    @InjectMocks
    private DetalleCarritoService service;

    @Test
    void deberiaCrearDetalleCarritoCuandoCarritoYVarianteExisten() {
        CarritoCompra carrito = CarritoCompra.builder().id(1L).build();
        VarianteProducto variante = VarianteProducto.builder().id(2L).sku("PIJ-S-ROSA").build();
        DetalleCarritoRequest request = new DetalleCarritoRequest();
        request.setCarritoCompraId(1L);
        request.setVarianteProductoId(2L);
        request.setCantidad(2);
        request.setPrecioUnitario(new BigDecimal("89900"));

        when(carritoCompraRepository.findById(1L)).thenReturn(Optional.of(carrito));
        when(varianteProductoRepository.findById(2L)).thenReturn(Optional.of(variante));
        when(repository.save(any(DetalleCarrito.class))).thenAnswer(inv -> inv.getArgument(0));

        DetalleCarrito creado = service.create(request);

        assertThat(creado.getCantidad()).isEqualTo(2);
        assertThat(creado.getPrecioUnitario()).isEqualByComparingTo("89900");
        verify(repository).save(any(DetalleCarrito.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoDetalleCarritoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}