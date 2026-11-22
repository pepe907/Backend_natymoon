package com.natymoo.backend.controller;

import com.natymoo.backend.entity.DireccionUsuario;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.service.DireccionUsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DireccionUsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
class DireccionUsuarioControllerTest extends BaseControllerWebTest {

    @MockBean
    private DireccionUsuarioService service;

    @Test
    void deberiaListarDireccionesConHttp200() throws Exception {
        when(service.findAll()).thenReturn(List.of(DireccionUsuario.builder().id(1L).build()));
        mockMvc.perform(get("/api/direcciones-usuario").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void deberiaRetornar404CuandoDireccionNoExiste() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("No encontrado"));
        mockMvc.perform(get("/api/direcciones-usuario/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}