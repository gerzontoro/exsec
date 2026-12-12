# EX-19a: una sola imagen con el frontend y el backend (monolito, ADR 0001).
# Se construye desde la raíz del repositorio:  docker build -t exsec .

# --- Etapa 1: compilar la interfaz (React + Vite) ---
FROM node:24-alpine AS frontend
WORKDIR /frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# --- Etapa 2: compilar el backend con la interfaz dentro del jar ---
FROM eclipse-temurin:25-jdk-alpine AS backend
WORKDIR /backend
COPY backend/mvnw backend/pom.xml ./
COPY backend/.mvn .mvn
# Se descargan las dependencias antes de copiar el código para aprovechar la caché de capas.
RUN ./mvnw -B -q dependency:go-offline
COPY backend/src src
# Spring Boot sirve lo que esté en classpath:/static.
COPY --from=frontend /frontend/dist src/main/resources/static
# Las pruebas ya corren en el CI; aquí solo se empaqueta.
RUN ./mvnw -B -q -DskipTests package && mv target/backend-*.jar app.jar

# --- Etapa 3: imagen final, solo con el JRE y sin root ---
FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S exsec && adduser -S -G exsec -u 10001 exsec
WORKDIR /app
COPY --from=backend --chown=exsec:exsec /backend/app.jar app.jar
USER exsec
# Render asigna PORT (10000 por defecto); en local se usa 8080.
ENV PORT=8080
EXPOSE 8080
# El plan gratuito de Render ofrece 512 MB de RAM y 0,1 CPU: se limita el heap y se usa el
# recolector más liviano. Se puede cambiar con la variable JAVA_OPTS.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xss512k -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
