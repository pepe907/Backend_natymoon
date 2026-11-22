package com.natymoo.backend.service;

import com.natymoo.backend.dto.CategoriaRequest;
import com.natymoo.backend.entity.Categoria;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.CategoriaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void deberiaCrearCategoriaConCategoriaPadreCuandoExiste() {
        Categoria padre = Categoria.builder().id(1L).nombre("Pijamas").activo(true).build();
        CategoriaRequest request = new CategoriaRequest();
        request.setNombre("Pijamas Térmicas");
        request.setDescripcion("Para frío");
        request.setCategoriaPadre(1L);

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(padre));
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        Categoria creada = categoriaService.create(request);

        assertThat(creada.getNombre()).isEqualTo("Pijamas Térmicas");
        assertThat(creada.getCategoriaPadre().getNombre()).isEqualTo("Pijamas");
        assertThat(creada.getActivo()).isTrue();
        verify(categoriaRepository, times(1)).save(any(Categoria.class));
    }

    @Test
    void deberiaLanzarExcepcionSiCategoriaPadreNoExiste() {
        CategoriaRequest request = new CategoriaRequest();
        request.setNombre("Subcategoría");
        request.setCategoriaPadre(99L);

        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoriaService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("No se encontro la categoria padre");
    }

    @Test
    void deberiaLanzarExcepcionAlEliminarCategoriaInexistente() {
        when(categoriaRepository.existsById(123L)).thenReturn(false);

        assertThatThrownBy(() -> categoriaService.delete(123L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("123");
    }
}