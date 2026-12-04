# =========================================================
# Etapa 1: Build de la aplicación Angular con Node.js
# =========================================================
FROM node:20-alpine AS build
WORKDIR /app

# Copiar paquetes e instalar dependencias
COPY package*.json ./
RUN npm ci

# Copiar el código fuente y compilar para producción
COPY . .
RUN npm run build -- --configuration production

# =========================================================
# Etapa 2: Servidor Nginx para producción
# =========================================================
FROM nginx:1.25-alpine

# Copiar archivos compilados de Angular al directorio estático de Nginx
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html

# Copiar configuración personalizada de Nginx para manejo de rutas Angular
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
