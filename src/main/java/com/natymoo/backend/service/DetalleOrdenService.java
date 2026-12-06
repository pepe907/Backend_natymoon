package com.natymoo.backend.service;

import com.natymoo.backend.dto.DetalleOrdenRequest;
import com.natymoo.backend.entity.DetalleOrden;
import com.natymoo.backend.entity.OrdenCompra;
import com.natymoo.backend.entity.VarianteProducto;
import com.natymoo.backend.exception.BadRequestException;
import com.natymoo.backend.exception.ResourceNotFoundException;
import com.natymoo.backend.repository.DetalleOrdenRepository;
import com.natymoo.backend.repository.OrdenCompraRepository;
import com.natymoo.backend.repository.VarianteProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DetalleOrdenService {

    private final DetalleOrdenRepository repository;
    private final VarianteProductoRepository varianteProductoRepository;
    private final OrdenCompraRepository ordenCompraRepository;

    @Transactional(readOnly = true)
    public List<DetalleOrden> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public DetalleOrden findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro detalle de orden con id: " + id));
    }

    public DetalleOrden create(DetalleOrdenRequest detalleOrdenRequest) {
        VarianteProducto variante = varianteProductoRepository.findById(detalleOrdenRequest.getVarianteProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("La Variante del producto no disponible"));

        OrdenCompra orden = ordenCompraRepository.findById(detalleOrdenRequest.getOrdenCompraId())
                .orElseThrow(() -> new ResourceNotFoundException("La orden del producto no disponible"));

        Integer cantidad = detalleOrdenRequest.getCantidad();
        if (cantidad == null || cantidad <= 0) {
            throw new BadRequestException("La cantidad debe ser mayor a cero");
        }

        if (Boolean.FALSE.equals(variante.getActivo())) {
            throw new BadRequestException("La variante del producto no esta activa");
        }

        int stockActual = variante.getStock() != null ? variante.getStock() : 0;
        if (stockActual < cantidad) {
            throw new BadRequestException("Stock insuficiente para la variante " + variante.getSku());
        }

        variante.setStock(stockActual - cantidad);
        varianteProductoRepository.save(variante);

        BigDecimal precioUnitario = detalleOrdenRequest.getPrecioUnitario() != null
                ? detalleOrdenRequest.getPrecioUnitario()
                : resolverPrecioVariante(variante);

        BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));

        DetalleOrden detalleOrden = DetalleOrden.builder()
                .variante(variante)
                .orden(orden)
                .cantidad(cantidad)
                .precioUnitario(precioUnitario)
                .subtotal(subtotal)
                .build();

        return repository.save(detalleOrden);
    }

    private BigDecimal resolverPrecioVariante(VarianteProducto variante) {
        BigDecimal precioBase = variante.getProducto() != null && variante.getProducto().getPrecioBase() != null
                ? variante.getProducto().getPrecioBase()
                : BigDecimal.ZERO;
        BigDecimal adicional = variante.getPrecioAdicional() != null
                ? variante.getPrecioAdicional()
                : BigDecimal.ZERO;
        return precioBase.add(adicional);
    }

    public DetalleOrden update(Long id, DetalleOrdenRequest detalleOrdenRequest) {
        DetalleOrden existente = findById(id);

        if (detalleOrdenRequest.getVarianteProductoId() != null) {
            VarianteProducto variante = varianteProductoRepository.findById(detalleOrdenRequest.getVarianteProductoId())
                    .orElseThrow(() -> new ResourceNotFoundException("La Variante del producto no disponible"));
            existente.setVariante(variante);
        }

        if (detalleOrdenRequest.getOrdenCompraId() != null) {
            OrdenCompra orden = ordenCompraRepository.findById(detalleOrdenRequest.getOrdenCompraId())
                    .orElseThrow(() -> new ResourceNotFoundException("La orden del producto no encontrada"));
            existente.setOrden(orden);
        }

        if (detalleOrdenRequest.getCantidad() != null) {
            existente.setCantidad(detalleOrdenRequest.getCantidad());
        }

        if (detalleOrdenRequest.getPrecioUnitario() != null) {
            existente.setPrecioUnitario(detalleOrdenRequest.getPrecioUnitario());
        }

        if (existente.getCantidad() != null && existente.getPrecioUnitario() != null) {
            existente.setSubtotal(existente.getPrecioUnitario().multiply(BigDecimal.valueOf(existente.getCantidad())));
        }

        return repository.save(existente);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("No se encontro detalle de orden con id: " + id);
        }
        repository.deleteById(id);
    }
}