package com.natymoo.backend.service;

import com.natymoo.backend.dto.DetalleOrdenRequest;
import com.natymoo.backend.entity.DetalleOrden;
import com.natymoo.backend.entity.OrdenCompra;
import com.natymoo.backend.entity.VarianteProducto;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.DetalleOrdenRepository;
import com.natymoo.backend.repository.OrdenCompraRepository;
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
class DetalleOrdenServiceTest {

    @Mock
    private DetalleOrdenRepository repository;

    @Mock
    private VarianteProductoRepository varianteProductoRepository;

    @Mock
    private OrdenCompraRepository ordenCompraRepository;

    @InjectMocks
    private DetalleOrdenService service;

    @Test
    void deberiaCrearDetalleOrdenCuandoVarianteYOrdenExisten() {
        VarianteProducto variante = VarianteProducto.builder().id(1L).build();
        OrdenCompra orden = OrdenCompra.builder().id(5L).build();
        DetalleOrdenRequest request = new DetalleOrdenRequest();
        request.setVarianteProductoId(1L);
        request.setOrdenCompraId(5L);
        request.setCantidad(1);
        request.setPrecioUnitario(new BigDecimal("89900"));

        when(varianteProductoRepository.findById(1L)).thenReturn(Optional.of(variante));
        when(ordenCompraRepository.findById(5L)).thenReturn(Optional.of(orden));
        when(repository.save(any(DetalleOrden.class))).thenAnswer(inv -> inv.getArgument(0));

        DetalleOrden creado = service.create(request);

        assertThat(creado.getCantidad()).isEqualTo(1);
        assertThat(creado.getOrden().getId()).isEqualTo(5L);
        verify(repository).save(any(DetalleOrden.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoDetalleOrdenNoExiste() {
        when(repository.findById(15L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(15L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}