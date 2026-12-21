package com.example.tarea3;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ValidarPrestamoResponse(
        boolean valido,
        String mensaje,
        List<ErrorValidacion> errores,
        String timestamp) {

    public static ValidarPrestamoResponse exito(String mensaje, String timestamp) {
        return new ValidarPrestamoResponse(true, mensaje, null, timestamp);
    }

    public static ValidarPrestamoResponse fallo(List<ErrorValidacion> errores, String timestamp) {
        return new ValidarPrestamoResponse(false, null, errores, timestamp);
    }
}
