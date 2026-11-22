package com.natymoo.backend.service;

import com.natymoo.backend.dto.CuponRequest;
import com.natymoo.backend.entity.Cupon;
import com.natymoo.backend.entity.TipoDescuento;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.CuponRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuponServiceTest {

    @Mock
    private CuponRepository cuponRepository;

    @InjectMocks
    private CuponService cuponService;

    @Test
    void deberiaCrearCuponRecortandoCodigoEInicializandoUsosEnCero() {
        CuponRequest request = new CuponRequest();
        request.setCodigo("  PIJAMA10  ");
        request.setTipoDescuento(TipoDescuento.PORCENTAJE);
        request.setValor(new BigDecimal("10"));
        request.setMontoMinimo(new BigDecimal("50000"));
        request.setFechaInicio(LocalDateTime.of(2026, 11, 1, 0, 0));
        request.setFechaFin(LocalDateTime.of(2026, 12, 31, 23, 59));
        request.setUsoMaximo(50);
        request.setActivo(true);

        when(cuponRepository.save(any(Cupon.class))).thenAnswer(inv -> inv.getArgument(0));

        Cupon creado = cuponService.create(request);

        assertThat(creado.getCodigo()).isEqualTo("PIJAMA10");
        assertThat(creado.getUsosActuales()).isZero();
        assertThat(creado.getActivo()).isTrue();
        verify(cuponRepository, times(1)).save(any(Cupon.class));
    }

    @Test
    void deberiaLanzarExcepcionSiUsoMaximoEsMenorQueUsosActuales() {
        Cupon existente = Cupon.builder()
                .id(1L)
                .codigo("PIJAMA10")
                .usosActuales(5)
                .build();

        CuponRequest request = new CuponRequest();
        request.setCodigo("PIJAMA10");
        request.setTipoDescuento(TipoDescuento.PORCENTAJE);
        request.setValor(new BigDecimal("10"));
        request.setFechaInicio(LocalDateTime.of(2026, 11, 1, 0, 0));
        request.setFechaFin(LocalDateTime.of(2026, 12, 31, 23, 59));
        request.setUsoMaximo(3);

        when(cuponRepository.findById(1L)).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> cuponService.update(1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("uso maximo");
    }

    @Test
    void deberiaLanzarExcepcionCuandoCuponNoExiste() {
        when(cuponRepository.findById(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cuponService.findById(77L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("77");
    }
}