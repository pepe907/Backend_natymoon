package com.natymoo.backend.service;

import com.natymoo.backend.dto.PagoRequest;
import com.natymoo.backend.entity.EstadoPago;
import com.natymoo.backend.entity.MetodoPago;
import com.natymoo.backend.entity.OrdenCompra;
import com.natymoo.backend.entity.Pago;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.OrdenCompraRepository;
import com.natymoo.backend.repository.PagoRepository;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private OrdenCompraRepository ordenCompraRepository;

    @InjectMocks
    private PagoService pagoService;

    @Test
    void deberiaCrearPagoConEstadoPendientePorDefectoCuandoOrdenExiste() {
        OrdenCompra orden = OrdenCompra.builder().id(10L).build();
        PagoRequest request = new PagoRequest();
        request.setOrdenId(10L);
        request.setMetodoPago(MetodoPago.NEQUI);
        request.setMonto(new BigDecimal("89900"));
        request.setReferenciaTransaccion("TX-998877");

        when(ordenCompraRepository.findById(10L)).thenReturn(Optional.of(orden));
        when(pagoRepository.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        Pago creado = pagoService.create(request);

        assertThat(creado.getOrden().getId()).isEqualTo(10L);
        assertThat(creado.getMetodoPago()).isEqualTo(MetodoPago.NEQUI);
        assertThat(creado.getEstado()).isEqualTo(EstadoPago.PENDIENTE);
        assertThat(creado.getMonto()).isEqualByComparingTo("89900");
        verify(pagoRepository, times(1)).save(any(Pago.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoOrdenNoExisteAlCrearPago() {
        PagoRequest request = new PagoRequest();
        request.setOrdenId(404L);

        when(ordenCompraRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pagoService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("La orden de la compra no encontrada");
    }

    @Test
    void deberiaLanzarExcepcionCuandoPagoNoExistePorId() {
        when(pagoRepository.findById(88L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pagoService.findById(88L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("88");
    }
}