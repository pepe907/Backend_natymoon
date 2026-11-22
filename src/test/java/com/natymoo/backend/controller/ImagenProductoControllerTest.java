package com.natymoo.backend.controller;

import com.natymoo.backend.entity.ImagenProducto;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.service.ImagenProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ImagenProductoController.class)
@AutoConfigureMockMvc(addFilters = false)
class ImagenProductoControllerTest extends BaseControllerWebTest {

    @MockBean
    private ImagenProductoService service;

    @Test
    void deberiaListarImagenesConHttp200() throws Exception {
        when(service.findAll()).thenReturn(List.of(ImagenProducto.builder().id(1L).build()));
        mockMvc.perform(get("/api/imagenes-producto").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void deberiaRetornar404CuandoImagenNoExiste() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("No encontrado"));
        mockMvc.perform(get("/api/imagenes-producto/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}