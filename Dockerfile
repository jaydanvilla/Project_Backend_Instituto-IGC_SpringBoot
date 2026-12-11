# ===================================================
# ETAPA 1: COMPILACIÓN
# ===================================================
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

# El wrapper de Maven descarga la distribución y la extrae con unzip.
RUN apk add --no-cache unzip ca-certificates

# Copiamos primero los archivos de Maven para aprovechar la caché de capas:
# si el pom no cambia, las dependencias descargadas se reutilizan.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw \
    && ./mvnw -B -DskipTests dependency:resolve

# Código fuente y empaquetado final (sin tests dentro de la imagen).
COPY src ./src
RUN ./mvnw clean package -DskipTests

# ===================================================
# ETAPA 2: EJECUCIÓN
# ===================================================
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Usuario sin privilegios para ejecutar la aplicación.
RUN addgroup -S spring && adduser -S spring -G spring

# Solo se copia el JAR ejecutable generado por Spring Boot.
COPY --from=build /app/target/backend-igc-*.jar app.jar

USER spring:spring

# Perfil de producción. Render debe definir las variables de entorno
# (DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET, SUPABASE_SECRET_KEY, etc.).
ENV SPRING_PROFILES_ACTIVE=prod
ENV PORT=8081

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
