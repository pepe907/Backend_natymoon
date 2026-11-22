package com.natymoo.backend.controller;

import com.natymoo.backend.entity.Rol;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.service.RolService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RolController.class)
@AutoConfigureMockMvc(addFilters = false)
class RolControllerTest extends BaseControllerWebTest {

    @MockBean
    private RolService service;

    @Test
    void deberiaListarRolesConHttp200() throws Exception {
        when(service.findAll()).thenReturn(List.of(Rol.builder().id(1L).descripcion("ADMIN").build()));
        mockMvc.perform(get("/api/roles").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void deberiaRetornar404CuandoRolNoExiste() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("No encontrado"));
        mockMvc.perform(get("/api/roles/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}