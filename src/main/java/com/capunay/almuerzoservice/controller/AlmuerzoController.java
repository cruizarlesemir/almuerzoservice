package com.capunay.almuerzoservice.controller;

import com.capunay.almuerzoservice.dto.AlmuerzoRequest;
import com.capunay.almuerzoservice.dto.AlmuerzoResponse;
import com.capunay.almuerzoservice.dto.ResumenDiaResponse;
import com.capunay.almuerzoservice.service.AlmuerzoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints protegidos con JWT para gestionar los pedidos de almuerzo del usuario autenticado.
 */
@RestController
@RequestMapping("/almuerzos")
public class AlmuerzoController {

    private final AlmuerzoService almuerzoService;

    public AlmuerzoController(AlmuerzoService almuerzoService) {
        this.almuerzoService = almuerzoService;
    }

    @GetMapping
    public ResponseEntity<List<AlmuerzoResponse>> listar(Authentication authentication) {
        return ResponseEntity.ok(almuerzoService.listarPorUsuario(authentication.getName()));
    }

    @GetMapping("/resumen")
    public ResponseEntity<ResumenDiaResponse> resumenDelDia(Authentication authentication) {
        return ResponseEntity.ok(almuerzoService.resumenDelDia(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlmuerzoResponse> obtenerPorId(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(almuerzoService.obtenerPorId(id, authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<AlmuerzoResponse> registrar(
            @Valid @RequestBody AlmuerzoRequest request,
            Authentication authentication) {
        AlmuerzoResponse creado = almuerzoService.registrar(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AlmuerzoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody AlmuerzoRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(almuerzoService.actualizar(id, request, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            Authentication authentication) {
        almuerzoService.eliminar(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
