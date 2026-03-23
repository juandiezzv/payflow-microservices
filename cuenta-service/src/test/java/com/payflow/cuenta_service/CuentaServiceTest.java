package com.payflow.cuenta_service;

import com.payflow.cuenta_service.model.Cuenta;
import com.payflow.cuenta_service.repository.CuentaRepository;
import com.payflow.cuenta_service.service.CuentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.swing.text.html.Option;
import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

// Le dice a JUnit que use Mockito para manejar los mocks
// Sin esto, @Mock y @InjectMocks no funcionan
@ExtendWith(MockitoExtension.class)
public class CuentaServiceTest
{
    // @Mock crea un objeto FALSO de CuentaRepository
    // No conecta a ninguna base de datos real
    // Solo simula el comportamiento que tú le indiques
    @Mock
    CuentaRepository cuentaRepository;

    // @InjectMocks crea el objeto REAL de CuentaService
    // Y le inyecta automáticamente el mock de CuentaRepository
    // Es como hacer: new CuentaService(cuentaRepository) pero automático
    @InjectMocks
    CuentaService cuentaService;

    // Variable que usaremos en todos los tests
    // La creamos aquí para no repetirla en cada test
    private Cuenta cuentaMock;

    // @BeforeEach se ejecuta ANTES de cada test automáticamente
    // Aquí preparamos los datos que necesita cada test
    // Es como el "Arrange" global que comparten todos los tests
    @BeforeEach
    void setUp()
    {
        // Creamos una cuenta falsa con datos conocidos
        // Así controlamos exactamente qué datos entran y qué esperamos
        cuentaMock = new Cuenta();
        cuentaMock.setId(1L);
        cuentaMock.setNumeroCuenta("PF1234567890");
        cuentaMock.setSaldo(new BigDecimal("1000.00"));
        cuentaMock.setEstado(Cuenta.EstadoCuenta.ACTIVA);
    }

    @Test
    void depositar_debeAumentarSaldo_cuandoMontoEsValido()
    {
        // ============ ARRANGE — preparar ============

        // when().thenReturn() — define el comportamiento del mock
        // "CUANDO alguien llame a findById(1L),
        //  ENTONCES devuelve la cuentaMock"
        // Sin esto, findById devolvería null y el test fallaría
        when(cuentaRepository.findById(1L))
                .thenReturn(Optional.of(cuentaMock));

        // any(Cuenta.class) — significa "cualquier objeto de tipo Cuenta"
        // "CUANDO alguien llame a save() con cualquier Cuenta,
        //  ENTONCES devuelve la cuentaMock"
        when(cuentaRepository.save(any(Cuenta.class)))
                .thenReturn(cuentaMock);

        // ============ ACT — ejecutar ============

        // Llamamos al método REAL que queremos probar
        // Este método internamente llamará a los mocks que configuramos
        Cuenta resultado = cuentaService.depositar(1L, new BigDecimal("500.00"));

        // ============ ASSERT — verificar ============

        // assertEquals(esperado, real)
        // Verifica que el saldo aumentó correctamente
        // 1000.00 + 500.00 = 1500.00
        assertEquals(new BigDecimal("1500.00"), resultado.getSaldo());

        // verify() — verifica que el mock fue llamado
        // times(1) — exactamente una vez
        // "Verifica que save() fue llamado exactamente 1 vez
        //  con cualquier objeto Cuenta"
        verify(cuentaRepository, times(1)).save(any(Cuenta.class));
    }

    @Test
    void depositar_debeLanzarExcepcion_cuandoMontoEsCero()
    {
        // ============ ARRANGE — preparar ============
        when(cuentaRepository.findById(1L))
                .thenReturn(Optional.of(cuentaMock));

        // Act & Assert juntos — cuando la excepción es el resultado esperado
        // assertThrows verifica que el método SÍ lanza la excepción
        // Si NO la lanza, el test FALLA
        // () -> es una lambda que ejecuta el método a probar
        assertThrows(RuntimeException.class, () ->
                cuentaService.depositar(1l, BigDecimal.ZERO));

        // never() — verifica que save() NUNCA fue llamado
        // Si el monto es inválido, no debería guardar nada
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }


    @Test
    void debitar_debeReducirSaldo_cuandoHaySaldoSuficiente()
    {
        // Arrange
        when(cuentaRepository.findById(1L))
                .thenReturn(Optional.of(cuentaMock));
        when(cuentaRepository.save(any(Cuenta.class)))
                .thenReturn(cuentaMock);

        // ============ ACT — ejecutar ============
        Cuenta resultado = cuentaService.debitar(1L,new BigDecimal("400.00"));

        // ============ ASSERT — verificar ============
        assertEquals(new BigDecimal("600.00"), resultado.getSaldo());
        verify(cuentaRepository, times(1)).save(any(Cuenta.class));
    }

    @Test
    void debitar_debeLanzarExcepcion_cuandoSaldoEsInsuficiente()
    {
        // ============ ARRANGE — preparar ============
        when(cuentaRepository.findById(1l))
                .thenReturn(Optional.of(cuentaMock));

        //act y assert a la vez
        // Assert — debe lanzar excepción porque 1500 > 1000
        assertThrows(RuntimeException.class, () -> cuentaService.debitar(1L, new BigDecimal("1500")));

        // Si lanzó excepción, save nunca debió llamarse
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    void buscarPorId_debeRetornarCuenta_cuandoExiste()
    {
        // ============ ARRANGE — preparar ============
        when(cuentaRepository.findById(1L))
                .thenReturn(Optional.of(cuentaMock));

        // Act
        Optional<Cuenta> resultado = cuentaService.buscarPorId(1L);

        // assertTrue — verifica que la condición es verdadera
        // isPresent() — verifica que el Optional tiene un valor
        assertTrue(resultado.isPresent());

        // Verifica que la cuenta devuelta tiene el número correcto
        assertEquals("PF1234567890", resultado.get().getNumeroCuenta());
    }

    @Test
    void buscarPorId_debeRetornarVacio_cuandoNoExiste()
    {
        // Arrange — simulamos que la BD no encuentra nada
        when(cuentaRepository.findById(2L))
                .thenReturn(Optional.empty()); // Optional vacío = no encontrado

        //Act
        Optional<Cuenta> resultado = cuentaService.buscarPorId(2L);

        // assertFalse — verifica que la condición es falsa
        // isPresent() es false cuando el Optional está vacío
        assertFalse(resultado.isPresent());

    }
}
