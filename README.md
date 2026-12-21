# tarea3-gabriel-fierro

**Usuario GitHub:** G-fierro

API REST que valida solicitudes de préstamo de la Biblioteca Central (Java 21, Spring Boot 4.2.1, Maven), desarrollada con TDD.

## Cómo ejecutar

```bash
mvn spring-boot:run
```

## Ejemplo de llamada con curl

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena":"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}'
```

Respuesta esperada:

```json
{
  "valido": true,
  "mensaje": "Préstamo validado correctamente",
  "timestamp": "2026-12-20T10:20:00Z"
}
```

## Informe SonarQube

### Tabla 1: Métricas antes y después de las mejoras

| Métrica          | Antes | Después |
|------------------|-------|---------|
| Bugs             | 1     | 0       |
| Vulnerabilidades | 0     | 0       |
| Cobertura        | 71.6% | 71.3%   |
| Code Smells      | 2     | 0       |

La cobertura baja levemente porque la regla agregada en `7167fbb` suma líneas al proyecto, mientras que el controlador, los DTOs y la configuración siguen sin pruebas. La cobertura del código nuevo es 100% y el Quality Gate "Sonar way" queda aprobado con 0 issues abiertos.

### Tabla 2: Commits de la rama feature/SonarQube

| Commit    | Problema reportado por SonarQube | Cambio realizado |
|-----------|----------------------------------|------------------|
| `13fd383` | Code Smell (java:S5976): 3 pruebas similares en `ValidadorPrestamoTest` que deberían agruparse en una prueba parametrizada | Se reemplazaron CP-01, CP-02 y CP-03 por un único `@ParameterizedTest` con `@CsvSource`, conservando el nombre de cada caso en el reporte |
| `92e9574` | Bug (java:S2677): el valor retornado por `readLine()` se descartaba al leer la cabecera de `libros.csv` en `ValidadorPrestamo` | Se reemplazó la lectura manual por `lector.lines().skip(1)`, que omite la cabecera de forma explícita, y `Collectors.toSet()` para armar el catálogo |
| `7167fbb` | Code Smell (java:S1068): campo privado `clock` declarado y no utilizado en `ValidadorPrestamo` | Se usó el campo para obtener la fecha actual e implementar la regla "la fecha de préstamo no puede ser posterior a la fecha actual", con su prueba correspondiente |