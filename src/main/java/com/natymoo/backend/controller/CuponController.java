package com.natymoo.backend.controller;

import com.natymoo.backend.dto.CuponRequest;
import com.natymoo.backend.dto.ValidarCuponRequest;
import com.natymoo.backend.entity.Cupon;
import com.natymoo.backend.service.CuponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cupones")
@RequiredArgsConstructor
@Tag(name = "Compras - Cupones", description = "Validar requiere estar autenticado; crear/editar/borrar/listar requiere ADMIN.")
public class CuponController {

    private final CuponService service;

    @Operation(summary = "Validar un cupon contra un subtotal")
    @PostMapping("/validar")
    public ResponseEntity<Map<String, Object>> validar(@Valid @RequestBody ValidarCuponRequest request) {
        return ResponseEntity.ok(service.validarCupon(request.codigo(), request.subtotal()));
    }

    @Operation(summary = "Listar cupones (ADMIN)")
    @GetMapping
    public ResponseEntity<List<Cupon>> listar() {
        return ResponseEntity.ok(service.findAll());
    }

    @Operation(summary = "Obtener cupon por id (ADMIN)")
    @GetMapping("/{id}")
    public ResponseEntity<Cupon> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Crear cupon (ADMIN)")
    @PostMapping
    public ResponseEntity<Cupon> crear(@Valid @RequestBody CuponRequest cuponRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(cuponRequest));
    }

    @Operation(summary = "Actualizar cupon (ADMIN)")
    @PutMapping("/{id}")
    public ResponseEntity<Cupon> actualizar(@PathVariable Long id, @Valid @RequestBody CuponRequest cuponRequest) {
        return ResponseEntity.ok(service.update(id, cuponRequest));
    }

    @Operation(summary = "Eliminar cupon (ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}