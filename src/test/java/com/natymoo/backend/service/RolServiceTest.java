package com.natymoo.backend.service;

import com.natymoo.backend.dto.RolRequest;
import com.natymoo.backend.entity.Rol;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.RolRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RolServiceTest {

    @Mock
    private RolRepository repository;

    @InjectMocks
    private RolService service;

    @Test
    void deberiaCrearRol() {
        RolRequest request = new RolRequest();
        request.setDescripcion("SUPERVISOR");

        when(repository.save(any(Rol.class))).thenAnswer(inv -> inv.getArgument(0));

        Rol creado = service.create(request);

        assertThat(creado.getDescripcion()).isEqualTo("SUPERVISOR");
        verify(repository).save(any(Rol.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoRolNoExiste() {
        when(repository.findById(70L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(70L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}