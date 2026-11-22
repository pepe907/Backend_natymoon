package com.natymoo.backend.controller;

import com.natymoo.backend.entity.DetalleOrden;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.service.DetalleOrdenService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DetalleOrdenController.class)
@AutoConfigureMockMvc(addFilters = false)
class DetalleOrdenControllerTest extends BaseControllerWebTest {

    @MockBean
    private DetalleOrdenService service;

    @Test
    void deberiaListarDetalleOrdenConHttp200() throws Exception {
        when(service.findAll()).thenReturn(List.of(DetalleOrden.builder().id(1L).build()));
        mockMvc.perform(get("/api/detalle-orden").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void deberiaRetornar404CuandoDetalleOrdenNoExiste() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("No encontrado"));
        mockMvc.perform(get("/api/detalle-orden/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}