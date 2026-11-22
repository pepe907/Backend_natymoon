package com.natymoo.backend.controller;

import com.natymoo.backend.entity.Cupon;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.service.CuponService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CuponController.class)
@AutoConfigureMockMvc(addFilters = false)
class CuponControllerTest extends BaseControllerWebTest {

    @MockBean
    private CuponService service;

    @Test
    void deberiaListarCuponesConHttp200() throws Exception {
        when(service.findAll()).thenReturn(List.of(Cupon.builder().id(1L).codigo("DESC10").build()));
        mockMvc.perform(get("/api/cupones").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void deberiaRetornar404CuandoCuponNoExiste() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("No encontrado"));
        mockMvc.perform(get("/api/cupones/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}