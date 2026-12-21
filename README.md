# ms-trazabilidad

Microservicio de **trazabilidad de pedidos** del reto *Plazoleta de comidas* (Pragma).
Guarda cada cambio de estado de un pedido. Le permite al cliente ver el historial y cuánto tiempo estuvo su pedido en cada estado, y al propietario medir la eficiencia de los pedidos de su restaurante.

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
domain/          → modelo OrderTrace, OrderTimeline (duración en cada estado), RestaurantEfficiency (tiempo por pedido y ranking de empleados), casos de uso y puertos (api / spi). Sin dependencias de frameworks.
application/     → DTOs, handler y mappers.
infrastructure/  → REST y seguridad (entrada), adaptador MongoDB y usuario autenticado del JWT (salida), configuración.
```

Cada cambio de estado es un documento de la colección `order_traces` con: `orderId`, `customerId`, `restaurantId`, `ownerId` (propietario del restaurante en ese momento), `employeeId` (vacío cuando el cambio lo hizo el cliente), `previousStatus` (vacío en la creación), `newStatus` y `changedAt`. Hay dos índices compuestos: `orderId + changedAt` para la consulta por pedido y `restaurantId + newStatus` para la eficiencia.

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
| `GET /api/v1/traces/restaurants/{restaurantId}/efficiency` | Solo `OWNER`, sobre su propio restaurante |
| Swagger (`/swagger-ui.html`, `/v3/api-docs`) | Público |

La consulta devuelve los cambios en orden cronológico. Cada registro trae `durationInStatus`, el tiempo que el pedido estuvo en ese estado en formato ISO-8601 (por ejemplo `PT12M30S`). El último registro trae `null` porque es el estado actual.

La eficiencia devuelve `orders` (cada pedido entregado con `createdAt`, `deliveredAt`, `duration` y el empleado que lo asignó, del más reciente al más antiguo) y `employeeRanking` (cada empleado con `averageDuration` y `deliveredOrders`, de menor a mayor tiempo medio). Los pedidos cancelados o en proceso no cuentan. Si el restaurante no tiene pedidos todavía, las dos listas vienen vacías.

Respuestas: `201` registrado, `200` consulta, `400` datos inválidos, `401` sin token, `403` rol no permitido, pedido de otro cliente o restaurante de otro propietario, `404` el pedido no tiene trazabilidad.

## Decisiones técnicas
- **MongoDB:** el reto sugiere una base NoSQL para la trazabilidad. Es un historial de solo inserción y se consulta siempre por pedido, sin joins.
- **Trazabilidad propia de cada pedido, no del restaurante:** se guarda `customerId` para que este servicio valide por sí mismo que el pedido es del cliente del token, sin llamar a Plazoleta.
- **La duración se calcula al consultar:** es la diferencia entre un cambio y el siguiente. No se guarda, así no hay datos derivados que se desincronicen.
- **El propietario viaja en cada traza:** Plazoleta envía el `ownerId` del restaurante, así este servicio valida solo que el restaurante es del propietario del token, sin llamar a Plazoleta (que ya depende de este servicio; llamarlo crearía un ciclo). Se toma el propietario de la traza más reciente.
- **A cada pedido se le cuenta el empleado que lo asignó** (el que lo pasó a "En preparación"), aunque lo haya entregado otro empleado del restaurante.
- **La eficiencia se calcula en el dominio, en Java:** son reglas de negocio puras y se prueban sin base de datos. Para volúmenes grandes, la mejora es paginar y calcular con una *aggregation pipeline* de MongoDB, o guardar un resumen por pedido al entregarlo.
- **Fecha del cambio enviada por Plazoleta:** es la hora real del cambio en el sistema que lo hizo, no la hora en que llegó la petición.
- **`changedAt` es un `Instant` (UTC):** un punto exacto en el tiempo, sin depender de la zona horaria del servidor. Las duraciones salen correctas aunque haya cambios de horario, y el JSON viaja como `"2026-12-19T17:00:00Z"`; quien lo muestra lo convierte a la hora local.
- **Limitación conocida:** `POST /api/v1/traces` confía en el token del usuario que reenvía Plazoleta. Con autenticación entre servicios (client credentials) solo Plazoleta podría registrar trazas.

## Flujo de trabajo
- Una rama por historia de usuario (`feature/HU-XX-descripcion`), integrada por Pull Request.
- Commits con [Conventional Commits](https://www.conventionalcommits.org/es/).
