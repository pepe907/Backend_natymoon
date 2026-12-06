package com.natymoo.backend.service;

import com.natymoo.backend.dto.CuponRequest;
import com.natymoo.backend.entity.Cupon;
import com.natymoo.backend.entity.TipoDescuento;
import com.natymoo.backend.exception.BadRequestException;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.CuponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class CuponService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final CuponRepository repository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<Cupon> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Cupon findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro cupon con id: " + id));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> validarCupon(String codigo, BigDecimal subtotal) {
        if (codigo == null || codigo.isBlank()) {
            throw new BadRequestException("El codigo del cupon es obligatorio");
        }

        Cupon cupon = repository.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Cupon no encontrado"));

        if (!Boolean.TRUE.equals(cupon.getActivo())) {
            throw new BadRequestException("El cupon no esta activo");
        }

        LocalDateTime ahora = LocalDateTime.now(clock);
        if (cupon.getFechaInicio() != null && ahora.isBefore(cupon.getFechaInicio())) {
            throw new BadRequestException("El cupon aun no esta vigente");
        }
        if (cupon.getFechaFin() != null && ahora.isAfter(cupon.getFechaFin())) {
            throw new BadRequestException("El cupon ha expirado");
        }

        int usosActuales = cupon.getUsosActuales() != null ? cupon.getUsosActuales() : 0;
        if (cupon.getUsoMaximo() != null && usosActuales >= cupon.getUsoMaximo()) {
            throw new BadRequestException("El cupon ha alcanzado su limite de usos");
        }

        BigDecimal base = subtotal != null ? subtotal : BigDecimal.ZERO;
        BigDecimal montoMinimo = cupon.getMontoMinimo() != null ? cupon.getMontoMinimo() : BigDecimal.ZERO;
        if (base.compareTo(montoMinimo) < 0) {
            throw new BadRequestException("El subtotal no alcanza el monto minimo del cupon (" + montoMinimo + ")");
        }

        BigDecimal descuento;
        if (cupon.getTipoDescuento() == TipoDescuento.PORCENTAJE) {
            descuento = base.multiply(cupon.getValor())
                    .divide(CIEN, 2, RoundingMode.HALF_UP);
        } else {
            descuento = cupon.getValor().setScale(2, RoundingMode.HALF_UP);
        }

        if (descuento.compareTo(base) > 0) {
            descuento = base;
        }

        return Map.of(
                "valido", true,
                "codigo", cupon.getCodigo(),
                "tipoDescuento", cupon.getTipoDescuento(),
                "descuento", descuento
        );
    }

    public Cupon create(CuponRequest cuponRequest) {
        Cupon cupon = Cupon.builder()
                .codigo(cuponRequest.getCodigo().trim())
                .tipoDescuento(cuponRequest.getTipoDescuento())
                .fechaInicio(cuponRequest.getFechaInicio())
                .fechaFin(cuponRequest.getFechaFin())
                .valor(cuponRequest.getValor())
                .montoMinimo(cuponRequest.getMontoMinimo())
                .usoMaximo(cuponRequest.getUsoMaximo())
                .usosActuales(0)
                .activo(!Boolean.FALSE.equals(cuponRequest.getActivo()))
                .build();

        return repository.save(cupon);
    }

    public Cupon update(Long id, CuponRequest request) {
        Cupon existente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encuentra el cupon con el id: " + id));

        if (request.getUsoMaximo() != null
                && existente.getUsosActuales() != null
                && request.getUsoMaximo() < existente.getUsosActuales()) {
            throw new IllegalArgumentException("El uso maximo no puede ser menor a los usos actuales");
        }

        existente.setCodigo(request.getCodigo().trim());
        existente.setTipoDescuento(request.getTipoDescuento());
        existente.setValor(request.getValor());
        existente.setMontoMinimo(request.getMontoMinimo());
        existente.setFechaInicio(request.getFechaInicio());
        existente.setFechaFin(request.getFechaFin());
        existente.setUsoMaximo(request.getUsoMaximo());

        if (request.getActivo() != null) {
            existente.setActivo(request.getActivo());
        }

        return repository.save(existente);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("No se encontro cupon con id: " + id);
        }
        repository.deleteById(id);
    }
}