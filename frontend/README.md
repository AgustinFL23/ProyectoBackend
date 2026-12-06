# Frontend de Papelería

Aplicación Angular standalone conectada a la API Spring Boot del proyecto. Usa Angular 21, TypeScript, RxJS y formularios reactivos; no requiere una biblioteca visual externa.

## Requisitos

- Node.js 22 LTS (y npm incluido).
- Backend accesible en `https://proyectobackend-wtqe.onrender.com` (o cambia el proxy para usar uno local).

## Instalar y ejecutar en desarrollo

Desde este directorio:

```bash
npm install
npm start
```

Abre `http://localhost:4200`. Angular usa `proxy.conf.json` para enviar las llamadas `/api` al backend en `https://proyectobackend-wtqe.onrender.com`. Si el backend usa otro host o puerto, cambia `target` en ese archivo. La aplicación conserva `/api` porque el backend define `server.servlet.context-path=/api`.

## URL base de API

La URL se configura con dos archivos:

- `src/environments/environment.ts` se usa con `ng serve` y conserva `apiUrl: '/api'` para pasar por el proxy.
- `src/environments/environment.prod.ts` se usa con `npm run build` y apunta a la URL pública del backend.

El build de producción reemplaza `environment.ts` por `environment.prod.ts` mediante `fileReplacements` en `angular.json`. Si el backend cambia de dominio, actualiza `environment.prod.ts` y, si el frontend vive en otro origen, agrega ese origen a `CORS_ALLOWED_ORIGINS` en Render.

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
