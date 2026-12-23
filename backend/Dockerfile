# Multi-stage build for StyleSync Spring Boot Backend
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S stylesync && adduser -S stylesync -G stylesync \
    && mkdir -p /app/uploads \
    && chown -R stylesync:stylesync /app

COPY --from=build /app/target/stylesync-backend-*.jar app.jar
USER stylesync

EXPOSE 8080
ENV SERVER_PORT=8080 \
    UPLOAD_DIR=/app/uploads

ENTRYPOINT ["java", "-jar", "app.jar"]
