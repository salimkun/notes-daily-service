# Multi-stage build untuk ukuran image yang kecil
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder

WORKDIR /app
COPY pom.xml .
# Download dependencies terlebih dahulu (layer caching)
RUN mvn dependency:go-offline -q

COPY src ./src
RUN mvn clean package -DskipTests -q

# -------------------------
# Runtime image
# -------------------------
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="alim"
LABEL description="Daily Notes REST API - Spring Boot"

WORKDIR /app

# Copy jar dari stage builder
COPY --from=builder /app/target/*.jar app.jar

# Volume untuk persistensi JSON file
VOLUME /app/data

EXPOSE 8080

# Jalankan aplikasi
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
