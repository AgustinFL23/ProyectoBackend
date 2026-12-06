# Frontend de Papelería

Aplicación Angular standalone conectada a la API Spring Boot del proyecto. Usa Angular 21, TypeScript, RxJS y formularios reactivos; no requiere una biblioteca visual externa.

## Requisitos

- Node.js 22 LTS (y npm incluido).
- Backend ejecutándose en `http://localhost:8080`, con su esquema y usuarios preparados.

## Instalar y ejecutar en desarrollo

Desde este directorio:

```bash
npm install
npm start
```

Abre `http://localhost:4200`. Angular usa `proxy.conf.json` para enviar las llamadas `/api` al backend en `http://localhost:8080`. Si el backend usa otro host o puerto, cambia `target` en ese archivo. La aplicación conserva `/api` porque el backend define `server.servlet.context-path=/api`.

## URL base de API

La URL se configura en `src/environments/environment.ts`, propiedad `apiUrl`. El valor incluido es `/api`:

- Para desarrollo, se recomienda conservar `/api` y cambiar el proxy según dónde escuche Spring Boot.
- Para un backend remoto servido en el mismo dominio, usa su ruta pública con el prefijo `/api`.
- Para un backend en otro dominio, usa la URL completa, por ejemplo `https://api.ejemplo.com/api`, y agrega el origen del frontend a `CORS_ALLOWED_ORIGINS` en el backend.

Como Angular compila la URL dentro del paquete, cualquier cambio debe hacerse antes de `npm start` o `npm run build`.

## Compilar y ejecutar con Docker

```bash
npm run build
```

El Dockerfile compila Angular y sirve la SPA con Nginx. `nginx.conf` envía `/api/` al servicio `backend:8080`, como lo nombra `docker-compose.yml`. Para levantar el frontend del compose, el backend debe estar ejecutándose y se habilita el perfil:

```bash
docker compose --profile frontend up -d --build
```

La interfaz queda en `http://localhost`. Las rutas del cliente usan fallback SPA a `index.html`.

## Acceso inicial

El backend crea cuentas iniciales de gerente y dependiente al iniciar. El README principal del repositorio documenta sus correos y contraseñas para desarrollo. Cambia esas credenciales antes de cualquier despliegue real.
