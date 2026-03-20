package com.payflow.transaccion_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cglib.core.Local;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transacciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaccion
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long cuentaOrigenId;

    @Column(nullable = false)
    private Long cuentaDestinoId;

    @Column(nullable = false)
    private BigDecimal monto;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoTransaccion estado;

    public enum EstadoTransaccion
    {
        PENDIENTE, COMPLETADA, FALLIDA
    }

    @Column(nullable = false)
    private LocalDateTime fechaTransaccion;

    private String descripcion;

    @PrePersist
    public void prePersist()
    {
        this.fechaTransaccion = LocalDateTime.now();
        if(this.estado == null) this.estado = EstadoTransaccion.PENDIENTE;
    }
}
