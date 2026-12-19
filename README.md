# ms-trazabilidad

Microservicio de **trazabilidad de pedidos** del reto *Plazoleta de comidas* (Pragma).
Guarda cada cambio de estado de un pedido y le permite al cliente ver el historial y cuánto tiempo estuvo su pedido en cada estado.

## Stack
- Java 21 · Spring Boot 4.2 · Gradle 9
- MongoDB 8 (Docker) · Spring Data MongoDB
- Spring Security · OAuth2 Resource Server (JWT RS256 con Nimbus)
- MapStruct · Lombok
- OpenAPI / Swagger (springdoc)
- JUnit 5 · Mockito · JaCoCo

## Arquitectura
Arquitectura hexagonal (puertos y adaptadores):

```
domain/          → modelo OrderTrace, OrderTimeline (calcula la duración en cada estado), casos de uso y puertos (api / spi). Sin dependencias de frameworks.
application/     → DTOs, handler y mappers.
infrastructure/  → REST y seguridad (entrada), adaptador MongoDB y usuario autenticado del JWT (salida), configuración.
```

Cada cambio de estado es un documento de la colección `order_traces` con: `orderId`, `customerId`, `restaurantId`, `employeeId` (vacío cuando el cambio lo hizo el cliente), `previousStatus` (vacío en la creación), `newStatus` y `changedAt`. Hay un índice compuesto `orderId + changedAt` para la consulta por pedido.

## Cómo correrlo
**Requisitos:** JDK 21 y Docker Desktop.

1. Copiar `.env.example` a `.env` y completar los valores.
2. Copiar la llave pública de `ms-plazoleta-usuarios` (solo la pública):
   ```
   mkdir keys
   copy ..\ms-plazoleta-usuarios\keys\public.pem keys\public.pem
   ```
3. Levantar MongoDB:
   ```
   docker compose up -d
   ```
4. Compilar y ejecutar pruebas:
   ```
   ./gradlew build
   ```
5. Ejecutar la aplicación (`TraceabilityApplication`) y abrir:
   http://localhost:8084/swagger-ui.html

## Endpoints
| Endpoint | Acceso |
|---|---|
| `POST /api/v1/traces` | `CUSTOMER` o `EMPLOYEE` (lo invoca Plazoleta reenviando el token de quien cambió el estado) |
| `GET /api/v1/traces/orders/{orderId}` | Solo `CUSTOMER`, sobre sus propios pedidos (el cliente se toma del token) |
| Swagger (`/swagger-ui.html`, `/v3/api-docs`) | Público |

La consulta devuelve los cambios en orden cronológico. Cada registro trae `durationInStatus`, el tiempo que el pedido estuvo en ese estado en formato ISO-8601 (por ejemplo `PT12M30S`). El último registro trae `null` porque es el estado actual.

Respuestas: `201` registrado, `200` consulta, `400` datos inválidos, `401` sin token, `403` rol no permitido o pedido de otro cliente, `404` el pedido no tiene trazabilidad.

## Decisiones técnicas
- **MongoDB:** el reto sugiere una base NoSQL para la trazabilidad. Es un historial de solo inserción y se consulta siempre por pedido, sin joins.
- **Trazabilidad propia de cada pedido, no del restaurante:** se guarda `customerId` para que este servicio valide por sí mismo que el pedido es del cliente del token, sin llamar a Plazoleta.
- **La duración se calcula al consultar:** es la diferencia entre un cambio y el siguiente. No se guarda, así no hay datos derivados que se desincronicen.
- **Fecha del cambio enviada por Plazoleta:** es la hora real del cambio en el sistema que lo hizo, no la hora en que llegó la petición.
- **`changedAt` es un `Instant` (UTC):** un punto exacto en el tiempo, sin depender de la zona horaria del servidor. Las duraciones salen correctas aunque haya cambios de horario, y el JSON viaja como `"2026-12-19T17:00:00Z"`; quien lo muestra lo convierte a la hora local.
- **Limitación conocida:** `POST /api/v1/traces` confía en el token del usuario que reenvía Plazoleta. Con autenticación entre servicios (client credentials) solo Plazoleta podría registrar trazas.

## Flujo de trabajo
- Una rama por historia de usuario (`feature/HU-XX-descripcion`), integrada por Pull Request.
- Commits con [Conventional Commits](https://www.conventionalcommits.org/es/).
