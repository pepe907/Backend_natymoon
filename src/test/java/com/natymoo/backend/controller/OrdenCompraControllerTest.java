package com.natymoo.backend.controller;

import com.natymoo.backend.entity.EstadoOrden;
import com.natymoo.backend.entity.OrdenCompra;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.security.CookieUtil;
import com.natymoo.backend.security.CustomUserDetailsService;
import com.natymoo.backend.security.JwtService;
import com.natymoo.backend.service.OrdenCompraService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrdenCompraController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrdenCompraControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrdenCompraService ordenCompraService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private CookieUtil cookieUtil;

    @MockBean
    private Clock clock;

    @BeforeEach
    void configurarClock() {
        Clock fijo = Clock.fixed(Instant.parse("2026-11-22T18:00:00Z"), ZoneOffset.UTC);
        doReturn(fijo.instant()).when(clock).instant();
        doReturn(fijo.getZone()).when(clock).getZone();
    }

    @Test
    void deberiaListarOrdenesConHttp200() throws Exception {
        OrdenCompra orden = OrdenCompra.builder()
                .id(10L)
                .subtotal(new BigDecimal("89900"))
                .total(new BigDecimal("89900"))
                .estado(EstadoOrden.PENDIENTE)
                .build();

        when(ordenCompraService.findAll()).thenReturn(List.of(orden));

        mockMvc.perform(get("/api/ordenes-compra")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
    }

    @Test
    void deberiaRetornar404CuandoOrdenNoExiste() throws Exception {
        when(ordenCompraService.findById(999L))
                .thenThrow(new ResourceNotFoundException("No se encontro orden de compra con id: 999"));

        mockMvc.perform(get("/api/ordenes-compra/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}