package com.natymoo.backend.service;

import com.natymoo.backend.dto.HistorialEstadoOrdenRequest;
import com.natymoo.backend.entity.EstadoOrden;
import com.natymoo.backend.entity.HistorialEstadoOrden;
import com.natymoo.backend.entity.OrdenCompra;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.HistorialEstadoOrdenRepository;
import com.natymoo.backend.repository.OrdenCompraRepository;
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
class HistorialEstadoOrdenServiceTest {

    @Mock
    private HistorialEstadoOrdenRepository repository;

    @Mock
    private OrdenCompraRepository ordenCompraRepository;

    @InjectMocks
    private HistorialEstadoOrdenService service;

    @Test
    void deberiaCrearHistorialCuandoOrdenExiste() {
        OrdenCompra orden = OrdenCompra.builder().id(10L).build();
        HistorialEstadoOrdenRequest request = new HistorialEstadoOrdenRequest();
        request.setOrdenCompraId(10L);
        request.setEstadoOrden(EstadoOrden.PAGADO);
        request.setComentario("Pago confirmado");

        when(ordenCompraRepository.findById(10L)).thenReturn(Optional.of(orden));
        when(repository.save(any(HistorialEstadoOrden.class))).thenAnswer(inv -> inv.getArgument(0));

        HistorialEstadoOrden creado = service.create(request);

        assertThat(creado.getEstado()).isEqualTo(EstadoOrden.PAGADO);
        assertThat(creado.getComentario()).isEqualTo("Pago confirmado");
        verify(repository).save(any(HistorialEstadoOrden.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoHistorialNoExiste() {
        when(repository.findById(21L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(21L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}