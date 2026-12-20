package com.example.tarea3;

import java.util.List;

public record ResultadoValidacion(boolean valido, List<ErrorValidacion> errores) {
}
