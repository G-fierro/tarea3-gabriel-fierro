package com.example.tarea3;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ValidadorPrestamoTest {

    // Fecha del sistema fija para que los tests no dependan del día de ejecución.
    private static final ZoneId ZONA = ZoneId.of("America/Santiago");
    private static final Clock RELOJ_FIJO =
            Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZONA);

    private ValidadorPrestamo validador;

    @BeforeEach
    void setUp() {
        validador = new ValidadorPrestamo(RELOJ_FIJO);
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("Solicitudes válidas dentro del plazo máximo son aceptadas")
    @CsvSource(delimiter = '|', value = {
        "CP-01: estudiante con plazo de 7 días es válido            | INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17",
        "CP-02: docente con plazo de exactamente 14 días es válido   | MAT-0107,12.345.678-5,docente,2026-12-01,2026-12-15",
        "CP-03: funcionario con plazo de exactamente 10 días es válido | FIS-0230,15.678.234-3,funcionario,2026-12-05,2026-12-15"
    })
    void solicitudValidaEsAceptada(String casoDePrueba, String solicitud) {
        ResultadoValidacion resultado = validador.validar(solicitud);

        assertAll(
                () -> assertTrue(resultado.valido()),
                () -> assertTrue(resultado.errores().isEmpty()));
    }

    @Test
    @DisplayName("CP-04: estudiante con plazo de 8 días supera el máximo")
    void cp04_estudianteConPlazoDe8DiasEsRechazado() {
        ResultadoValidacion resultado =
                validador.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-18");

        assertAll(
                () -> assertFalse(resultado.valido()),
                () -> assertEquals(1, resultado.errores().size()),
                () -> assertEquals("fecha_devolucion", resultado.errores().get(0).campo()),
                () -> assertEquals(
                        "El plazo excede el máximo permitido para el tipo de usuario",
                        resultado.errores().get(0).mensaje()));
    }

    @Test
    @DisplayName("CP-05: RUT con dígito verificador incorrecto es rechazado")
    void cp05_rutConDigitoVerificadorIncorrectoEsRechazado() {
        ResultadoValidacion resultado =
                validador.validar("MAT-0107,12.345.678-9,docente,2026-12-01,2026-12-15");

        assertAll(
                () -> assertFalse(resultado.valido()),
                () -> assertEquals(1, resultado.errores().size()),
                () -> assertEquals("rut_usuario", resultado.errores().get(0).campo()),
                () -> assertEquals(
                        "Dígito verificador incorrecto",
                        resultado.errores().get(0).mensaje()));
    }

    @Test
    @DisplayName("CP-06: código de libro inexistente en el catálogo es rechazado")
    void cp06_codigoDeLibroInexistenteEsRechazado() {
        ResultadoValidacion resultado =
                validador.validar("INF-9999,20.345.678-6,estudiante,2026-11-10,2026-11-17");

        assertAll(
                () -> assertFalse(resultado.valido()),
                () -> assertEquals(1, resultado.errores().size()),
                () -> assertEquals("codigo_libro", resultado.errores().get(0).campo()),
                () -> assertEquals(
                        "Código no encontrado en el catálogo",
                        resultado.errores().get(0).mensaje()));
    }

    @Test
    @DisplayName("Fecha de préstamo posterior a la fecha actual es rechazada")
    void fechaPrestamoPosteriorAHoyEsRechazada() {
        // El reloj fijo marca 2026-12-20; el préstamo es del día siguiente.
        ResultadoValidacion resultado =
                validador.validar("INF-0042,20.345.678-6,estudiante,2026-12-21,2026-12-25");

        assertAll(
                () -> assertFalse(resultado.valido()),
                () -> assertEquals(1, resultado.errores().size()),
                () -> assertEquals("fecha_prestamo", resultado.errores().get(0).campo()),
                () -> assertEquals(
                        "La fecha de préstamo no puede ser posterior a la fecha actual",
                        resultado.errores().get(0).mensaje()));
    }
}
