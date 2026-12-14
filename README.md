# Papelería Backend

API REST para la gestión de una papelería: autenticación JWT, empleados, productos, ventas, compras, cajas, turnos, incidencias, archivos, correos y bitácora.

## Estado actual

- Backend Spring Boot funcional y probado contra PostgreSQL en Neon.
- Esquema creado con `guia.sql`: 11 tablas y datos de ejemplo.
- Autenticación JWT con usuarios semilla.
- Empleados: listar, obtener, crear y actualizar; sin borrado físico.
- CORS abierto con `CORS_ALLOWED_ORIGINS=*` para permitir cualquier frontend; la API sigue protegida por JWT.
- `render.yaml` listo para desplegar en Render.
- Frontend Angular disponible en `frontend/`, todavía no desplegado en Render.

## Stack

- Java 21 / Spring Boot 3.2.5
- Spring Security + JWT
- Spring Data JPA + Hibernate
- PostgreSQL en Neon (compatible con Supabase y YugabyteDB)
- Esquema administrado con `guia.sql`; no se usa Flyway
- Swagger / OpenAPI
- Docker y Docker Compose
- Frontend Angular 21 + Nginx

## Requisitos

- Docker y Docker Compose
- Para producción: cuenta de Render y una base PostgreSQL pública, actualmente Neon
- Opcional para desarrollo local: Node.js 22 si se ejecuta el frontend sin Docker

## Ejecución local

```bash
docker compose up -d --build
```

Servicios:

- Backend: `http://localhost:8080/api`
- Swagger: `http://localhost:8080/api/swagger-ui.html`
- PostgreSQL local: `localhost:5432`
- Frontend, si se activa el perfil: `http://localhost`

Para detener:

```bash
docker compose down
```

Para eliminar también los datos locales:

```bash
docker compose down -v
```

El `docker-compose.yml` usa su propia configuración de PostgreSQL local. El archivo `.env` de la raíz es para ejecutar el backend contra Neon y **no lo lee Docker Compose automáticamente**.

## Credenciales iniciales

Estas cuentas se crean automáticamente al iniciar si no existen:

| Rol | Correo | Contraseña |
|---|---|---|
| Gerente | `gerente@papeleria.com` | `Gerente123!` |
| Dependiente | `dependiente@papeleria.com` | `Dependiente123!` |

Cambia estas contraseñas antes de usar el sistema en producción.

## Variables de entorno

| Variable | Obligatoria | Descripción |
|---|---|---|
| `PORT` | Render | Puerto asignado por Render. La app usa `8080` si no existe. |
| `SPRING_DATASOURCE_URL` | Sí | URL JDBC de PostgreSQL. Usar el host directo de Neon. |
| `SPRING_DATASOURCE_USERNAME` | Sí | Usuario de la base. |
| `SPRING_DATASOURCE_PASSWORD` | Sí | Contraseña de la base. |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | Recomendada | Usar `validate`. |
| `SPRING_JPA_SHOW_SQL` | No | `false` en producción. |
| `JWT_SECRET` | Sí | Secreto para firmar JWT. En Render se genera automáticamente. |
| `MAIL_PROVIDER` | Recomendada | `smtp` en local, `brevo` en Render. |
| `MAIL_FROM` | Sí para correos | Remitente verificado en Brevo o cuenta de Gmail local. |
| `MAIL_FROM_NAME` | No | Nombre visible del remitente. |
| `BREVO_API_KEY` | Sí en Render | API key de Brevo. |
| `SPRING_MAIL_USERNAME` | Solo local | Cuenta de Gmail para SMTP local. |
| `SPRING_MAIL_PASSWORD` | Solo local | Contraseña de aplicación de Gmail. |
| `CORS_ALLOWED_ORIGINS` | Según frontend | `*` para permitir cualquier origen o una lista separada por comas. |
| `FILE_UPLOAD_DIR` | No | Directorio de archivos. En Render Free usar `/tmp/uploads`. |
| `JAVA_TOOL_OPTIONS` | No | En Render Free: `-XX:MaxRAMPercentage=70.0`. |

El archivo `.env` local no se sube a Git ni se lee automáticamente en Render. En Render las variables se configuran en **Environment** o se importan desde un `.env`.

## Correo: Gmail local y Brevo en Render

El backend soporta dos transportes de correo:

- **Local:** Gmail SMTP con `MAIL_PROVIDER=smtp`, `SPRING_MAIL_USERNAME` y `SPRING_MAIL_PASSWORD`.
- **Render:** Brevo por API HTTPS con `MAIL_PROVIDER=brevo`, `BREVO_API_KEY` y `MAIL_FROM`.

Render Free bloquea los puertos SMTP `25`, `465` y `587`; por eso producción usa Brevo, que funciona por HTTPS en el puerto 443. No configures el SMTP relay de Brevo en Render Free.

`EmailService` mantiene la misma lógica de negocio y delega el envío en `SmtpEmailSender` o `BrevoEmailSender` según `MAIL_PROVIDER`. El remitente de `MAIL_FROM` debe estar verificado en Brevo. El plan gratuito permite 300 correos por día.

Los adjuntos se envían en Base64. Brevo acepta una lista específica de extensiones y limita el tamaño total del mensaje; el backend valida el archivo antes de enviarlo.

## Base de datos en Neon

1. Crea un proyecto en Neon.
2. Copia la **URL directa**, no la que contiene `-pooler`, desde **Connect**.
3. Ejecuta el esquema:

```bash
psql "postgresql://<usuario>:<password>@<host-neon>/<database>?sslmode=require&channel_binding=require" -f guia.sql
```

4. Verifica en **Neon Console > SQL Editor** que existan las tablas y los datos de ejemplo.

Ejemplo de conexión para Spring Boot:

```text
SPRING_DATASOURCE_URL=jdbc:postgresql://<host-neon>/<database>?sslmode=require
SPRING_DATASOURCE_USERNAME=<usuario>
SPRING_DATASOURCE_PASSWORD=<password>
SPRING_JPA_HIBERNATE_DDL_AUTO=validate
```

Notas:

- `channel_binding=require` se usa con `psql`; para JDBC basta con `sslmode=require`.
- No uses el host `-pooler` para Hibernate al inicio.
- `guia.sql` solo crea tablas y datos; no crea la base.
- La base debe ser accesible públicamente para que Render pueda conectarse.

Si la entrega exige Supabase o YugabyteDB, el proyecto es compatible: cambia únicamente las variables de conexión y ejecuta `guia.sql` en la nueva instancia.

## Despliegue en Render

El repositorio incluye `render.yaml` para desplegar el backend como **Web Service** con Docker.

### Opción A: Blueprint desde GitHub

1. Sube el repositorio a GitHub.
2. En Render entra a **New > Blueprint**.
3. Conecta el repositorio.
4. Render detecta `render.yaml` y crea el servicio `papeleria-backend`.
5. Completa las variables marcadas con `sync: false`:
   - `SPRING_DATASOURCE_URL`
   - `SPRING_DATASOURCE_USERNAME`
   - `SPRING_DATASOURCE_PASSWORD`
   - `BREVO_API_KEY`
   - `MAIL_FROM`
   - `CORS_ALLOWED_ORIGINS`
6. Render genera `JWT_SECRET`.
7. Espera el deploy y abre la URL pública.

La URL tendrá la forma:

```text
https://papeleria-backend.onrender.com/api/swagger-ui.html
```

### Opción B: Web Service manual

1. En Render selecciona **New > Web Service**.
2. Conecta el repositorio de GitHub.
3. Configura:
   - **Language/Runtime:** Docker
   - **Root Directory:** `backend`
   - **Dockerfile Path:** `Dockerfile`
   - **Plan:** Free
   - **Health Check Path:** `/api/v3/api-docs`
4. Agrega las variables de entorno de la tabla anterior. En Render configura `MAIL_PROVIDER=brevo`, `BREVO_API_KEY` y `MAIL_FROM`; no uses Gmail SMTP en Render Free.
5. Despliega.

## CORS

La aplicación usa `CorsConfig` con `setAllowedOriginPatterns`, por lo que acepta `*` incluso con credenciales:

```text
CORS_ALLOWED_ORIGINS=*
```

También acepta una lista separada por comas:

```text
http://localhost:4200,https://tu-frontend.onrender.com
```

CORS abierto no desactiva la seguridad: los endpoints siguen requiriendo el token JWT y los permisos por rol.

## Roles y permisos

| Rol | Acceso |
|---|---|
| `GERENTE` | Todos los módulos, incluido empleados, proveedores, compras, incidencias, archivos, correos y bitácora. |
| `DEPENDIENTE` | Login, recuperación, `/auth/me`, productos, ventas y cajas abiertas/cerrar caja. |

Las reglas están en `SecurityConfig`.

## Empleados

Todos los endpoints requieren token de `GERENTE`.

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/empleados` | Listar empleados |
| GET | `/api/empleados/{id}` | Obtener empleado |
| POST | `/api/empleados` | Crear empleado |
| PUT | `/api/empleados/{id}` | Actualizar empleado |

Crear:

```json
{
  "nombre": "Juan Pérez",
  "email": "juan@papeleria.com",
  "password": "Temporal123!",
  "rol": "DEPENDIENTE",
  "activo": true
}
```

Actualizar:

```json
{
  "nombre": "Juan Pérez",
  "email": "juan@papeleria.com",
  "rol": "GERENTE",
  "activo": true,
  "password": null
}
```

Reglas:

- No existe `DELETE`; para desactivar se envía `activo: false`.
- Un gerente no puede desactivar su propio usuario.
- No se puede dejar el sistema sin gerentes activos.
- La contraseña es obligatoria al crear y opcional al actualizar.
- La contraseña se guarda con BCrypt y nunca se devuelve en la respuesta.
- Un empleado desactivado no puede iniciar sesión y su token deja de ser válido.

## Limitaciones de Render Free

- **512 MB de RAM.** El servicio puede reiniciarse si se queda sin memoria.
- **Se suspende tras 15 minutos sin tráfico.** La primera petición puede tardar en despertar.
- **Sin disco persistente.** Los archivos subidos se pierden al reiniciar o redeploy.
- **SMTP saliente bloqueado.** Render Free bloquea los puertos `25`, `465` y `587`; usa Brevo por HTTPS.
- Para archivos persistentes, usa un disco de Render (plan pago), S3/Cloud Storage o un volumen externo.
- Si usas disco persistente, cambia `FILE_UPLOAD_DIR` al punto de montaje, por ejemplo `/var/data/uploads`.

Configuración recomendada para Render Free:

```text
FILE_UPLOAD_DIR=/tmp/uploads
SPRING_JPA_SHOW_SQL=false
JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=70.0
```

## Verificación del despliegue

```bash
curl https://<tu-servicio>.onrender.com/api/v3/api-docs
```

Swagger:

```text
https://<tu-servicio>.onrender.com/api/swagger-ui.html
```

Login:

```bash
curl -X POST https://<tu-servicio>.onrender.com/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"gerente@papeleria.com","password":"Gerente123!"}'
```

## Endpoints principales

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Iniciar sesión |
| GET | `/api/auth/me` | Perfil autenticado |
| POST | `/api/auth/recuperar-password` | Solicitar recuperación |
| GET/POST/PUT | `/api/empleados/**` | Empleados, solo Gerente |
| GET/POST/PUT/DELETE | `/api/productos/**` | Productos |
| GET/POST/PUT/DELETE | `/api/proveedores/**` | Proveedores |
| GET/POST | `/api/compras/**` | Compras |
| GET/POST | `/api/ventas/**` | Ventas |
| GET | `/api/ventas/{id}/pdf` | Descargar comprobante no fiscal de venta en PDF |
| GET/POST/PUT | `/api/cajas/**` | Cajas |
| GET/POST/PUT/DELETE | `/api/turnos/**` | Turnos |
| GET/POST/DELETE | `/api/incidencias/**` | Incidencias |
| GET/POST/DELETE | `/api/files/**` | Archivos |
| POST | `/api/emails/**` | Correos |
| GET | `/api/bitacora` | Bitácora, solo Gerente |

Compras y ventas son documentos inmutables: no tienen actualización ni borrado porque afectan stock y caja. Incidencias no tienen actualización. Los detalles de compra y venta se gestionan desde su documento principal.

Swagger documenta los detalles de cada endpoint.

## Seguridad

- No subas `.env`, credenciales ni el archivo de conexión de Neon al repositorio.
- Rota cualquier contraseña que haya estado expuesta.
- Configura `JWT_SECRET`, la contraseña de la base y la API key de Brevo en Render.
- Rota la contraseña de aplicación de Gmail si se usó en local y no la subas al repositorio.
- Usa HTTPS; Render lo proporciona automáticamente.
- Revisa los roles en `SecurityConfig` antes de exponer nuevos módulos.
- CORS abierto no reemplaza la autenticación: todas las rutas privadas siguen validando JWT.

## Frontend

El directorio `frontend/` contiene una aplicación Angular standalone conectada a la API: acceso y recuperación de contraseña, resumen, inventario, ventas, cajas, compras, proveedores, turnos, incidencias, archivos, correos y bitácora. Consulta `frontend/README.md` para instalarla, configurar la URL de API y ejecutarla localmente o con Docker.

En desarrollo, `frontend/proxy.conf.json` redirige `/api` al backend en Render. El build de producción reemplaza `environment.ts` por `environment.prod.ts`, que contiene la URL pública de la API. Si el frontend se sirve desde otro dominio, configura `CORS_ALLOWED_ORIGINS` en el backend.

El frontend todavía no tiene configuración de despliegue para Render. Su Dockerfile actual usa Node 22 y Nginx, y el `nginx.conf` envía `/api/` al servicio `backend:8080` de Docker Compose.
