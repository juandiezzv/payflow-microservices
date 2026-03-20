package com.payflow.cuenta_service.service;

import com.payflow.cuenta_service.model.Cuenta;
import com.payflow.cuenta_service.repository.CuentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 *
 * orElseThrow() — en lugar de devolver un Optional vacío, lanza una excepción si no encuentra la cuenta. Lo usamos en depositar y debitar porque necesitamos la cuenta sí o sí para operar.
 * BigDecimal.compareTo() — para comparar montos financieros nunca uses == ni >. Usa siempre compareTo():
 *
 * UUID — para generar el número de cuenta usamos UUID que genera un identificador único universal. Le agregamos el prefijo "PF" de PayFlow y tomamos los primeros 10 caracteres.
 * do-while — generamos el número y verificamos que no exista en la base de datos. Si existe, generamos otro. Así garantizamos que sea único.
 *
 * **/

@Service
@RequiredArgsConstructor
public class CuentaService
{
    private final CuentaRepository cuentaRepository;

    public List<Cuenta> listarPorUsuario(Long usuarioId)
    {
        return cuentaRepository.findByUsuarioId(usuarioId);
    }

    public Optional<Cuenta> buscarPorId(Long id)
    {
        return cuentaRepository.findById(id);
    }

    public Optional<Cuenta> buscarPorNumeroCuenta(String numeroCuenta)
    {
        return cuentaRepository.findByNumeroCuenta(numeroCuenta);
    }

    public Cuenta crear(Long usuarioId)
    {
        Cuenta cuenta = new Cuenta();
        cuenta.setUsuarioId(usuarioId);
        cuenta.setNumeroCuenta(generarNumeroCuenta());
        return cuentaRepository.save(cuenta);
    }

    public Cuenta depositar(Long id, BigDecimal monto)
    {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));

        if(monto.compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new RuntimeException(("El monto debe ser mayor a cero"));
        }

        cuenta.setSaldo(cuenta.getSaldo().add(monto));
        return cuentaRepository.save(cuenta);
    }


    public Cuenta debitar(Long id, BigDecimal monto)
    {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));

        if (monto.compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new RuntimeException("El monto debe ser mayor a cero");
        }

        if (cuenta.getSaldo().compareTo(monto) < 0)
        {
            throw new RuntimeException("Saldo insuficiente");
        }

        cuenta.setSaldo(cuenta.getSaldo().subtract(monto));
        return cuentaRepository.save(cuenta);
    }

    private String generarNumeroCuenta() {
        String numero;
        do {
            numero = "PF" + UUID.randomUUID().toString()
                    .replace("-", "")
                    .substring(0, 10)
                    .toUpperCase();
        } while (cuentaRepository.existsByNumeroCuenta(numero));
        return numero;
    }

}
