package com.payflow.transaccion_service.controller;

import com.payflow.transaccion_service.model.Transaccion;
import com.payflow.transaccion_service.service.TransaccionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/transacciones")
@RequiredArgsConstructor
public class TransaccionController
{
    private final TransaccionService transaccionService;

    @PostMapping
    public ResponseEntity<Transaccion> realizar(@RequestBody Map<String, Object> body)
    {
        try
        {
            Long cuentaOrigenId = Long.valueOf(body.get("cuentaOrigenId").toString());
            Long cuentaDestinoId = Long.valueOf(body.get("cuentaDestinoId").toString());
            BigDecimal monto = new BigDecimal(body.get("monto").toString());
            String descripcion = body.getOrDefault("descripcion", "").toString();

            Transaccion transaccion = transaccionService.realizar(
                    cuentaOrigenId, cuentaDestinoId, monto, descripcion);

            return ResponseEntity.status(HttpStatus.CREATED).body(transaccion);
        } catch (Exception e)
        {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/historial/{cuentaId}")
    public ResponseEntity<List<Transaccion>> historial(@PathVariable Long cuentaId) {
        return ResponseEntity.ok(transaccionService.historial(cuentaId));
    }
}
