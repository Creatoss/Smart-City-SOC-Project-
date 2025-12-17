# Dockerfile.light
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder

WORKDIR /build

# Copier les fichiers nécessaires pour le cache
COPY pom.xml .
COPY src ./src

# Télécharger les dépendances et construire
RUN mvn dependency:go-offline
RUN mvn clean package -DskipTests

# Image finale
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Installer des outils utiles pour le débogage
RUN apk add --no-cache curl busybox-extras

# Copier l'application
COPY --from=builder /build/target/Getway-0.0.1-SNAPSHOT.jar app.jar


EXPOSE 8080



ENTRYPOINT ["java", "-jar", "app.jar"]