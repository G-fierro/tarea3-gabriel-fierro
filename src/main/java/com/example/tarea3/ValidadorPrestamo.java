package com.example.tarea3;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ValidadorPrestamo {

    public static final String CAMPO_CADENA = "cadena";

    private static final String SEPARADOR = ",";
    private static final String ARCHIVO_CATALOGO = "libros.csv";
    private static final int CANTIDAD_CAMPOS = 5;

    private static final int POS_CODIGO_LIBRO = 0;
    private static final int POS_RUT_USUARIO = 1;
    private static final int POS_TIPO_USUARIO = 2;
    private static final int POS_FECHA_PRESTAMO = 3;
    private static final int POS_FECHA_DEVOLUCION = 4;

    private static final String CAMPO_CODIGO_LIBRO = "codigo_libro";
    private static final String CAMPO_RUT_USUARIO = "rut_usuario";
    private static final String CAMPO_FECHA_PRESTAMO = "fecha_prestamo";
    private static final String CAMPO_FECHA_DEVOLUCION = "fecha_devolucion";

    private static final String MSG_CANTIDAD_CAMPOS = "La cadena debe contener exactamente 5 campos";
    private static final String MSG_CODIGO_NO_ENCONTRADO = "Código no encontrado en el catálogo";
    private static final String MSG_DIGITO_VERIFICADOR_INCORRECTO = "Dígito verificador incorrecto";
    private static final String MSG_PRESTAMO_POSTERIOR_A_HOY =
            "La fecha de préstamo no puede ser posterior a la fecha actual";
    private static final String MSG_PLAZO_EXCEDIDO =
            "El plazo excede el máximo permitido para el tipo de usuario";

    private static final Map<String, Integer> PLAZO_MAXIMO_DIAS = Map.of(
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
        String[] campos = solicitud == null ? new String[0] : solicitud.split(SEPARADOR, -1);
        if (campos.length != CANTIDAD_CAMPOS) {
            return new ResultadoValidacion(false, List.of(new ErrorValidacion(CAMPO_CADENA, MSG_CANTIDAD_CAMPOS)));
        }

        List<ErrorValidacion> errores = Stream.of(
                        validarCodigoLibro(campos[POS_CODIGO_LIBRO]),
                        validarRutUsuario(campos[POS_RUT_USUARIO]),
                        validarFechaPrestamo(campos[POS_FECHA_PRESTAMO]),
                        validarFechaDevolucion(
                                campos[POS_FECHA_DEVOLUCION],
                                campos[POS_FECHA_PRESTAMO],
                                campos[POS_TIPO_USUARIO]))
                .flatMap(Optional::stream)
                .toList();

        return new ResultadoValidacion(errores.isEmpty(), errores);
    }

    private Optional<ErrorValidacion> validarCodigoLibro(String codigo) {
        return errorSi(!catalogo.contains(codigo), CAMPO_CODIGO_LIBRO, MSG_CODIGO_NO_ENCONTRADO);
    }

    private Optional<ErrorValidacion> validarRutUsuario(String rut) {
        String[] partes = rut.replace(".", "").split("-");
        char dvIngresado = partes[1].charAt(0);
        char dvCalculado = calcularDigitoVerificador(partes[0]);
        return errorSi(dvIngresado != dvCalculado, CAMPO_RUT_USUARIO, MSG_DIGITO_VERIFICADOR_INCORRECTO);
    }

    private Optional<ErrorValidacion> validarFechaPrestamo(String fechaPrestamo) {
        boolean posteriorAHoy = LocalDate.parse(fechaPrestamo).isAfter(LocalDate.now(clock));
        return errorSi(posteriorAHoy, CAMPO_FECHA_PRESTAMO, MSG_PRESTAMO_POSTERIOR_A_HOY);
    }

    private Optional<ErrorValidacion> validarFechaDevolucion(
            String fechaDevolucion, String fechaPrestamo, String tipoUsuario) {
        long dias = ChronoUnit.DAYS.between(LocalDate.parse(fechaPrestamo), LocalDate.parse(fechaDevolucion));
        return errorSi(dias > PLAZO_MAXIMO_DIAS.get(tipoUsuario), CAMPO_FECHA_DEVOLUCION, MSG_PLAZO_EXCEDIDO);
    }

    private static Optional<ErrorValidacion> errorSi(boolean condicion, String campo, String mensaje) {
        return condicion ? Optional.of(new ErrorValidacion(campo, mensaje)) : Optional.empty();
    }

    private static char calcularDigitoVerificador(String numero) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        return switch (resto) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> (char) ('0' + resto);
        };
    }

    private Set<String> cargarCatalogo() {
        InputStream entrada = getClass().getClassLoader().getResourceAsStream(ARCHIVO_CATALOGO);
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            return lector.lines()
                    .skip(1) // encabezado: codigo,titulo
                    .map(linea -> linea.split(SEPARADOR)[0])
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
