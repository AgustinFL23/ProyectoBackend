# =========================================================
# Etapa 1: Build con Maven y JDK 21
# =========================================================
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Descarga de dependencias (Caché de capas de Docker)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia de código fuente y compilación del ejecutable JAR
COPY src ./src
RUN mvn clean package -DskipTests

# =========================================================
# Etapa 2: Imagen Runtime ligera (JRE 21)
# =========================================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Crear usuario no-root y directorio de uploads con permisos correctos
RUN addgroup -S appgroup && adduser -S appuser -G appgroup \
    && mkdir -p /app/uploads \
    && chown -R appuser:appgroup /app

# Copiar artefacto JAR generado en la etapa de build
COPY --from=build --chown=appuser:appgroup /app/target/*.jar app.jar

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
