package com.natymoo.backend.controller;

import com.natymoo.backend.entity.DetalleCarrito;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.service.DetalleCarritoService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DetalleCarritoController.class)
@AutoConfigureMockMvc(addFilters = false)
class DetalleCarritoControllerTest extends BaseControllerWebTest {

    @MockBean
    private DetalleCarritoService service;

    @Test
    void deberiaListarDetalleCarritoConHttp200() throws Exception {
        when(service.findAll()).thenReturn(List.of(DetalleCarrito.builder().id(1L).build()));
        mockMvc.perform(get("/api/detalle-carrito").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void deberiaRetornar404CuandoDetalleCarritoNoExiste() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("No encontrado"));
        mockMvc.perform(get("/api/detalle-carrito/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}