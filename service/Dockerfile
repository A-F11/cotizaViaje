# ===== Dependencias (se cachean mientras no cambie el pom.xml) =====
FROM maven:3.9-eclipse-temurin-21 AS deps
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# ===== Pruebas: el pipeline construye hasta aquí con --target test =====
# Usan el perfil "test" (H2 en memoria), no necesitan MySQL. Si falla una prueba, falla el build.
FROM deps AS test
COPY src src
RUN mvn -B test

# ===== Compilar =====
FROM deps AS build
COPY src src
RUN mvn -B -q package -DskipTests

# ===== Ejecutar =====
# La imagen alpine trae busybox wget, que usa el healthcheck del compose.
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S -G app app
COPY --from=build --chown=app:app /app/target/*.jar app.jar
USER app
# Solo informativo: el puerto NO se publica en el host, edge-proxy entra por la red de Docker.
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
