package com.natymoo.backend.controller;

import com.natymoo.backend.entity.Producto;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.security.CookieUtil;
import com.natymoo.backend.security.CustomUserDetailsService;
import com.natymoo.backend.security.JwtService;
import com.natymoo.backend.service.ProductoService;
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

@WebMvcTest(ProductoController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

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
    void deberiaListarProductosConHttp200() throws Exception {
        Producto p1 = Producto.builder()
                .id(1L)
                .nombre("Pijama Ositos")
                .precioBase(new BigDecimal("89900"))
                .activo(true)
                .build();

        when(productoService.findAll()).thenReturn(List.of(p1));

        mockMvc.perform(get("/api/productos")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Pijama Ositos"));
    }

    @Test
    void deberiaRetornar404CuandoProductoNoExiste() throws Exception {
        when(productoService.findById(99L))
                .thenThrow(new ResourceNotFoundException("No se encontro producto con id: 99"));

        mockMvc.perform(get("/api/productos/99")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}