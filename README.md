# Examen 2 — Microservicio de Estacionamiento

Microservicio en **Kotlin + Spring Boot 4** que gestiona espacios de
estacionamiento y tickets de entrada/salida de vehículos, con arquitectura en
capas y autenticación JWT (AWS Cognito) como OAuth2 Resource Server.

> ⚠️ **Antes de entregar:** renombra este repositorio en GitHub siguiendo la
> nomenclatura pedida: `ae_2026_01_[nrc]_[nombre]_[apellido]` (reemplaza los
> corchetes con tus datos reales).

## Arquitectura

```
src/main/kotlin/com/pucetec/exam2/
├── config/          SecurityConfig (OAuth2 Resource Server / JWT)
├── controllers/      ParkingController
├── dto/               Request/Response DTOs
├── entities/         ParkingSpaceEntity, TicketEntity, SpaceStatus
├── exceptions/       Excepciones personalizadas + GlobalExceptionHandler
├── mappers/          ParkingSpaceMapper, TicketMapper
├── repositories/     ParkingSpaceRepository, TicketRepository
└── services/         ParkingService (orquesta los dos repositorios)
```

## Modelo de datos (2 tablas)

- **parking_spaces**: `id`, `code` (único), `status` (`DISPONIBLE` / `OCUPADO`)
- **tickets**: `id`, `plate`, `entry_time`, `exit_time` (nullable), `parking_space_id` (FK)

Al **entrar**: se busca el espacio por `code`, se valida que exista y que
esté libre, se marca `OCUPADO` y se crea el ticket.
Al **salir**: se busca el ticket abierto (sin `exit_time`) por placa, se
cierra (`exit_time = now()`) y se libera el espacio (`DISPONIBLE`).

## Endpoints

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/parking/spaces/available` | Público | Lista los espacios disponibles |
| POST | `/api/parking/entry` | Privado (JWT) | Registra entrada `{ "plate": "ABC-123", "spaceCode": "A1" }` |
| POST | `/api/parking/exit` | Privado (JWT) | Registra salida `{ "plate": "ABC-123" }` |

### Excepciones y códigos HTTP

| Excepción | Código | Cuándo ocurre |
|---|---|---|
| `ParkingSpaceNotFoundException` | 404 | El `spaceCode` enviado en `/entry` no existe |
| `TicketNotFoundException` | 404 | No hay un ticket abierto con esa placa en `/exit` |
| `SpaceAlreadyOccupiedException` | 409 | **(Validación de negocio adicional)** El espacio ya está `OCUPADO` |
| Sin token / token inválido | 401 | Manejado automáticamente por Spring Security (OAuth2 Resource Server) |

## Cómo correr el proyecto

### 1. Levantar PostgreSQL

```bash
docker compose up -d
```

Esto crea la base `exam2db` (usuario `exam2user` / password `exam2pass`) en
`localhost:5432`. Los datos de conexión ya están en
`src/main/resources/application.yaml`.

Al iniciar, `data.sql` siembra 4 espacios de ejemplo: `A1`, `A2`, `A3`, `A4`
(todos `DISPONIBLE`), para que puedas probar `/entry` sin tener que insertarlos
manualmente.

### 2. Levantar la aplicación

```bash
./gradlew bootRun
```

La app queda en `http://localhost:8080`.

### 3. Probar con Postman

1. Importa `evidence/postman_collection.json`.
2. Setea la variable `base_url` = `http://localhost:8080`.
3. Obtén un JWT válido del User Pool de Cognito del curso (ver instrucciones
   en `evidence/README.md`) y pégalo en la variable `token`.
4. Ejecuta los 8 requests de la colección (éxito + 401 + 404 + 409) y toma
   captura de cada uno para la carpeta `evidence/`.

### 4. Correr los tests con cobertura (IntelliJ)

1. Click derecho sobre `src/test/kotlin/.../services/ParkingServiceTest.kt`
   → **Run 'ParkingServiceTest' with Coverage**.
2. Verifica que `ParkingService` (el service que usa los dos repositorios)
   quede en **100% Line** y **100% Branch**.
3. Toma la captura del reporte para `evidence/`.

Los 6 tests de `ParkingServiceTest` cubren:
- `getAvailableSpaces` (camino feliz)
- `registerEntry`: espacio inexistente (404), espacio ya ocupado (409),
  camino feliz (201)
- `registerExit`: ticket inexistente (404), camino feliz (200)

## Seguridad (JWT / Cognito)

- `issuer-uri`: `https://cognito-idp.us-east-1.amazonaws.com/us-east-1_yzwNALI2A`
- El endpoint `GET /api/parking/spaces/available` está permitido sin token.
- Cualquier otro endpoint exige `Authorization: Bearer <token>` válido,
  validado contra el `issuer-uri` de Cognito (sin tabla de usuarios propia).

## Checklist de entrega

- [ ] Renombrar repo a `ae_2026_01_[nrc]_[nombre]_[apellido]`.
- [ ] Subir a GitHub incluyendo `docker-compose.yml`.
- [ ] Captura de **Run with Coverage** (100% línea/rama en `ParkingService`) en `evidence/`.
- [ ] Capturas de Postman de los 8 casos (éxito + 401 + 404 + 409) en `evidence/`.
- [ ] Colección de Postman exportada en `evidence/postman_collection.json` (ya incluida).
- [ ] Link del repositorio a la mano para la entrega.
