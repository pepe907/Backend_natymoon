package com.natymoo.backend.controller;

import com.natymoo.backend.entity.Pago;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.service.PagoService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PagoController.class)
@AutoConfigureMockMvc(addFilters = false)
class PagoControllerTest extends BaseControllerWebTest {

    @MockBean
    private PagoService service;

    @Test
    void deberiaListarPagosConHttp200() throws Exception {
        when(service.findAll()).thenReturn(List.of(Pago.builder().id(1L).build()));
        mockMvc.perform(get("/api/pagos").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void deberiaRetornar404CuandoPagoNoExiste() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("No encontrado"));
        mockMvc.perform(get("/api/pagos/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}