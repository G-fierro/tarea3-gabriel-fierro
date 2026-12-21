# tarea3-gabriel-fierro

Sistema de validación de solicitudes de préstamo de la Biblioteca Central de la Universidad de La Frontera.

## Requisitos

- Java 21
- Maven 3.9+ (o el wrapper incluido: `mvnw` / `mvnw.cmd`)

## Ejecutar

```bash
./mvnw spring-boot:run
```

En Windows: `mvnw.cmd spring-boot:run`. La aplicación queda en `http://localhost:8080`.

## Pruebas y cobertura

```bash
./mvnw test
```

El reporte de JaCoCo se genera en `target/site/jacoco/` (`index.html` y `jacoco.xml` para SonarQube).

## Endpoint

`POST /api/prestamos/validar`

Recibe una solicitud con 5 campos separados por coma:

```
codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion
```

### Ejemplo con curl

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena": "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}'
```

Respuesta (HTTP 200):

```json
{
  "valido": true,
  "mensaje": "Préstamo validado correctamente",
  "timestamp": "2026-12-20T10:20:00Z"
}
```

En PowerShell (Windows), usar `curl.exe` y escapar las comillas del JSON:

```powershell
curl.exe -X POST http://localhost:8080/api/prestamos/validar -H "Content-Type: application/json" -d '{\"cadena\": \"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17\"}'
```

### Respuestas posibles

| Caso | HTTP | Cuerpo |
|---|---|---|
| Solicitud válida | 200 | `valido: true`, `mensaje`, `timestamp` |
| Uno o más campos inválidos | 200 | `valido: false`, `errores` (en el orden de la cadena), `timestamp` |
| La cadena no tiene exactamente 5 campos | 400 | `valido: false`, un único error de campo `cadena`, `timestamp` |

Ejemplo de solicitud con errores:

```bash
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena": "INF-0042,20.345.678-9,estudiante,2026-11-10,2026-11-18"}'
```

```json
{
  "valido": false,
  "errores": [
    { "campo": "rut_usuario", "mensaje": "Dígito verificador incorrecto" },
    { "campo": "fecha_devolucion", "mensaje": "El plazo excede el máximo permitido para el tipo de usuario" }
  ],
  "timestamp": "2026-12-20T10:20:00Z"
}
```
