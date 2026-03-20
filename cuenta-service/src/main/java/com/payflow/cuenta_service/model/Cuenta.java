package com.payflow.cuenta_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * BigDecimal — para el saldo usamos BigDecimal en lugar de double o float. En el sector financiero esto es crítico porque double tiene errores de precisión:
 *
 * @PrePersist — es un método que JPA ejecuta automáticamente justo antes de insertar el registro en la base de datos. Lo usamos para asignar valores por defecto: fecha de creación, saldo en cero y estado ACTIVA.
 **
 **/

@Entity
@Table(name = "cuentas")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cuenta
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numeroCuenta;

    @Column(nullable = false)
    private Long usuarioId;

    @Column(nullable = false)
    private BigDecimal saldo;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoCuenta estado;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    public enum EstadoCuenta
    {
        ACTIVA, INACTIVA, BLOQUEADA
    }

    @PrePersist
    public void prePersist()
    {
        this.fechaCreacion = LocalDateTime.now();
        if (this.saldo == null ) this.saldo = BigDecimal.ZERO;
        if (this.estado == null ) this.estado = EstadoCuenta.ACTIVA;
    }
}
