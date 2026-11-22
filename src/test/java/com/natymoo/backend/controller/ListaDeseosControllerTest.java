package com.natymoo.backend.controller;

import com.natymoo.backend.entity.ListaDeseos;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.service.ListaDeseosService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ListaDeseosController.class)
@AutoConfigureMockMvc(addFilters = false)
class ListaDeseosControllerTest extends BaseControllerWebTest {

    @MockBean
    private ListaDeseosService service;

    @Test
    void deberiaListarListaDeseosConHttp200() throws Exception {
        when(service.findAll()).thenReturn(List.of(ListaDeseos.builder().id(1L).build()));
        mockMvc.perform(get("/api/lista-deseos").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void deberiaRetornar404CuandoItemListaDeseosNoExiste() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("No encontrado"));
        mockMvc.perform(get("/api/lista-deseos/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}