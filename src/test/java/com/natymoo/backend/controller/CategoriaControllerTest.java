package com.natymoo.backend.controller;

import com.natymoo.backend.entity.Categoria;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.security.CookieUtil;
import com.natymoo.backend.security.CustomUserDetailsService;
import com.natymoo.backend.security.JwtService;
import com.natymoo.backend.service.CategoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CategoriaController.class)
@AutoConfigureMockMvc(addFilters = false)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CategoriaService categoriaService;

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
    void deberiaListarCategoriasConHttp200() throws Exception {
        Categoria cat = Categoria.builder().id(1L).nombre("Pijamas").activo(true).build();
        when(categoriaService.findAll()).thenReturn(List.of(cat));

        mockMvc.perform(get("/api/categorias")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Pijamas"));
    }

    @Test
    void deberiaRetornar404CuandoCategoriaNoExiste() throws Exception {
        when(categoriaService.findById(404L))
                .thenThrow(new ResourceNotFoundException("No se encontro categoria con id: 404"));

        mockMvc.perform(get("/api/categorias/404")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}