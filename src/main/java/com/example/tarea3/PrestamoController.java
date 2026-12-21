package com.example.tarea3;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private static final String MSG_PRESTAMO_VALIDO = "Préstamo validado correctamente";

    private final ValidadorPrestamo validador;
    private final Clock clock;

    public PrestamoController(ValidadorPrestamo validador, Clock clock) {
        this.validador = validador;
        this.clock = clock;
    }

    @PostMapping("/validar")
    public ResponseEntity<ValidarPrestamoResponse> validar(@RequestBody ValidarPrestamoRequest request) {
        ResultadoValidacion resultado = validador.validar(request.cadena());
        String timestamp = Instant.now(clock).truncatedTo(ChronoUnit.SECONDS).toString();

        if (resultado.valido()) {
            return ResponseEntity.ok(ValidarPrestamoResponse.exito(MSG_PRESTAMO_VALIDO, timestamp));
        }

        HttpStatus estado = esErrorDeCadena(resultado) ? HttpStatus.BAD_REQUEST : HttpStatus.OK;
        return ResponseEntity.status(estado).body(ValidarPrestamoResponse.fallo(resultado.errores(), timestamp));
    }

    private static boolean esErrorDeCadena(ResultadoValidacion resultado) {
        return resultado.errores().stream()
                .anyMatch(error -> ValidadorPrestamo.CAMPO_CADENA.equals(error.campo()));
    }
}
