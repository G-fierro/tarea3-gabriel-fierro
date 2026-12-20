package com.example.tarea3;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ValidadorPrestamo {

    private static final Map<String, Integer> PLAZO_MAXIMO = Map.of(
            "estudiante", 7,
            "funcionario", 10,
            "docente", 14);

    private final Clock clock;
    private final Set<String> catalogo;

    public ValidadorPrestamo(Clock clock) {
        this.clock = clock;
        this.catalogo = cargarCatalogo();
    }

    public ResultadoValidacion validar(String solicitud) {
        String[] campos = solicitud.split(",", -1);
        List<ErrorValidacion> errores = new ArrayList<>();

        if (!catalogo.contains(campos[0])) {
            errores.add(new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"));
        }

        if (!digitoVerificadorValido(campos[1])) {
            errores.add(new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));
        }

        LocalDate prestamo = LocalDate.parse(campos[3]);
        LocalDate devolucion = LocalDate.parse(campos[4]);
        long dias = ChronoUnit.DAYS.between(prestamo, devolucion);
        if (dias > PLAZO_MAXIMO.get(campos[2])) {
            errores.add(new ErrorValidacion("fecha_devolucion",
                    "El plazo excede el máximo permitido para el tipo de usuario"));
        }

        return new ResultadoValidacion(errores.isEmpty(), errores);
    }

    private boolean digitoVerificadorValido(String rut) {
        String[] partes = rut.replace(".", "").split("-");
        String numero = partes[0];
        char dvIngresado = partes[1].charAt(0);

        int suma = 0;
        int multiplicador = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        char dvCalculado = switch (resto) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> (char) ('0' + resto);
        };
        return dvCalculado == dvIngresado;
    }

    private Set<String> cargarCatalogo() {
        Set<String> codigos = new HashSet<>();
        InputStream entrada = getClass().getClassLoader().getResourceAsStream("libros.csv");
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            lector.readLine();
            String linea;
            while ((linea = lector.readLine()) != null) {
                codigos.add(linea.split(",")[0]);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return codigos;
    }
}
