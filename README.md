# FixFlow

Marketplace de servicios técnicos (electricidad, climatización, plomería, cómputo y electrodomésticos). El **cliente** solicita servicios y el **prestador** los publica y los atiende. Proyecto del equipo MUAI-TEAM para Taller de Programación IV.

## Estructura

```
FixFlow/
├── FixFlow-App/   App Android (Kotlin, Jetpack Compose, Room, OkHttp)
├── backend/       API REST (Node, Express, SQLite con Drizzle)
└── docs/          Registro de prompts utilizados con IA
```

### App Android
Arquitectura MVVM por capas:

```
ui/screens → FixFlowViewModel → FixFlowRepository → Room (local) + FixFlowApi (REST)
```

- `ui/screens/` y `ui/components/`: pantallas y componentes de Compose.
- `data/`: entidades y DAO de Room, repositorio y cliente REST (`FixFlowApi.kt`).
- `notifications/`: notificaciones del sistema.
- La app guarda una copia local en Room y la sincroniza con el servidor cada 8 segundos mientras hay sesión.

### Backend
Patrón controller → service → base de datos:

```
server.js → controllers/ → services/ → db/ (Drizzle + SQLite)
```

Tablas: `users`, `sessions`, `services`, `service_requests` y `request_status_history`. Las migraciones están en `backend/db/drizzle/`.

## Funcionalidades

| Entidad | Crear | Consultar | Modificar | Eliminar |
|---|---|---|---|---|
| Usuario | Registro | Login y perfil | — | — |
| Servicio | Publicar | Catálogo y mis servicios | Editar | Desactivar (`isActive`) |
| Solicitud | Crear | Listas y detalle | Cambiar estado | Cancelar |

Estados de una solicitud: Pendiente, Aceptada, En curso, Completada, Rechazada y Cancelada.

## API REST

Prefijo `/api`. Todas las rutas, salvo `/auth/*`, requieren el token de sesión.

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/auth/register` | Registro con rol |
| POST | `/auth/login` | Inicio de sesión |
| GET / POST | `/services` | Catálogo / publicar servicio |
| GET | `/services/mine` | Servicios del prestador |
| PATCH | `/services/:id` | Editar o activar/desactivar |
| GET / POST | `/requests` | Listar / crear solicitud |
| PATCH | `/requests/:id/status` | Cambiar el estado |

Estado del servidor: `GET /health`.

## Cómo ejecutarlo

### 1. Backend (Node 22 o superior)

```bash
cd backend
npm install
npm run seed     # datos de ejemplo
npm start        # http://localhost:3000
```

Con Docker: `docker compose up --build` dentro de `backend/`.

Cuentas del seed (contraseña `FixFlow2026`):

| Rol | Correo |
|---|---|
| Cliente | sofia.mendoza@correo.com |
| Prestador | carlos.mendez@fixflow.do |
| Prestador | elena.vargas@fixflow.do |
| Prestador | roberto.salinas@fixflow.do |
| Prestador | lucia.paredes@fixflow.do |

### 2. App Android

1. Abre `FixFlow-App/` en Android Studio y deja que sincronice Gradle.
2. Ejecuta en un emulador. `FixFlowApi.kt` usa `BASE_URL = http://10.0.2.2:3000/api`, que es el `localhost` de la computadora visto desde el emulador.
3. En un teléfono físico cambia `BASE_URL` por la IP de tu máquina en la red, por ejemplo `http://192.168.1.25:3000/api`.

### Flujo de prueba

1. Inicia sesión como prestador y publica un servicio.
2. Cierra sesión, entra como cliente y solicita ese servicio.
3. Vuelve al prestador y acepta, inicia y completa la solicitud.
4. El cliente ve el cambio de estado en su lista de solicitudes.

## Uso de IA

La interfaz y la arquitectura base se generaron con Google AI Studio y Google Stitch. La conexión de la app con el backend se desarrolló con Claude Code. Los prompts están en [`docs/PROMPTS.md`](docs/PROMPTS.md).

## Prototipo .NET MAUI

Existe un cliente alternativo en .NET MAUI que usa este mismo backend, tomando como referencia la revisión `b19e30b` del contrato de la API.
