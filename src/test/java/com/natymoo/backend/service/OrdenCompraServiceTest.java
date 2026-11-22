package com.natymoo.backend.service;

import com.natymoo.backend.dto.OrdenCompraRequest;
import com.natymoo.backend.entity.DireccionUsuario;
import com.natymoo.backend.entity.EstadoOrden;
import com.natymoo.backend.entity.OrdenCompra;
import com.natymoo.backend.entity.Usuario;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.CuponRepository;
import com.natymoo.backend.repository.DireccionUsuarioRepository;
import com.natymoo.backend.repository.OrdenCompraRepository;
import com.natymoo.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdenCompraServiceTest {

    @Mock
    private OrdenCompraRepository repository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CuponRepository cuponRepository;

    @Mock
    private DireccionUsuarioRepository direccionUsuarioRepository;

    @InjectMocks
    private OrdenCompraService service;

    @Test
    void deberiaCrearOrdenCompraCuandoUsuarioYDireccionExisten() {
        Usuario usuario = Usuario.builder().id(1L).build();
        DireccionUsuario direccion = DireccionUsuario.builder().id(2L).build();

        OrdenCompraRequest request = new OrdenCompraRequest();
        request.setUsuarioId(1L);
        request.setDireccionId(2L);
        request.setSubtotal(new BigDecimal("89900"));
        request.setDescuento(BigDecimal.ZERO);
        request.setCostoEnvio(BigDecimal.ZERO);
        request.setTotal(new BigDecimal("89900"));
        request.setEstado(EstadoOrden.PENDIENTE);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(direccionUsuarioRepository.findById(2L)).thenReturn(Optional.of(direccion));
        when(repository.save(any(OrdenCompra.class))).thenAnswer(inv -> inv.getArgument(0));

        OrdenCompra creada = service.create(request);

        assertThat(creada.getTotal()).isEqualByComparingTo("89900");
        assertThat(creada.getEstado()).isEqualTo(EstadoOrden.PENDIENTE);
        verify(repository).save(any(OrdenCompra.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoOrdenNoExiste() {
        when(repository.findById(101L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(101L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}