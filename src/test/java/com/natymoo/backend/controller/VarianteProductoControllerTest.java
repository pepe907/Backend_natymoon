package com.natymoo.backend.controller;

import com.natymoo.backend.entity.VarianteProducto;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.service.VarianteProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VarianteProductoController.class)
@AutoConfigureMockMvc(addFilters = false)
class VarianteProductoControllerTest extends BaseControllerWebTest {

    @MockBean
    private VarianteProductoService service;

    @Test
    void deberiaListarVariantesConHttp200() throws Exception {
        when(service.findAll()).thenReturn(List.of(VarianteProducto.builder().id(1L).sku("SKU1").build()));
        mockMvc.perform(get("/api/variantes-producto").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void deberiaRetornar404CuandoVarianteNoExiste() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("No encontrado"));
        mockMvc.perform(get("/api/variantes-producto/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}