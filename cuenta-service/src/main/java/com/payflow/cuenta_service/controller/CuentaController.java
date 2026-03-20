package com.payflow.cuenta_service.controller;


import com.payflow.cuenta_service.model.Cuenta;
import com.payflow.cuenta_service.service.CuentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController
{
    private final CuentaService cuentaService;

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Cuenta>> listarPorUsuario(@PathVariable Long usuarioId)
    {
        return ResponseEntity.ok(cuentaService.listarPorUsuario(usuarioId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cuenta> buscarPorId(@PathVariable Long id)
    {
        return cuentaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<Cuenta> crear(@PathVariable Long usuarioId) {
        Cuenta nueva = cuentaService.crear(usuarioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    @PutMapping("/{id}/depositar")
    public ResponseEntity<Cuenta> depositar(
            @PathVariable Long id,
            @RequestBody Map<String, BigDecimal> body) {
        try
        {
            BigDecimal monto = body.get("monto");
            return ResponseEntity.ok(cuentaService.depositar(id, monto));
        } catch (RuntimeException e)
        {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/debitar")
    public ResponseEntity<Cuenta> debitar(
            @PathVariable Long id,
            @RequestBody Map<String, BigDecimal> body) {
        try {
            BigDecimal monto = body.get("monto");
            return ResponseEntity.ok(cuentaService.debitar(id, monto));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
