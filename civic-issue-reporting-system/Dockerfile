# ---- Stage 1: Build Spring Boot JAR ----
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /build

COPY backend/pom.xml ./pom.xml
RUN mvn dependency:go-offline -B

COPY backend/src ./src
RUN mvn package -DskipTests -B

# ---- Stage 2: Slim JRE Runtime ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /build/target/*.jar /app/app.jar
COPY frontend /app/frontend

ENV FRONTEND_DIR=/app/frontend/
ENV UPLOAD_DIR=/tmp/uploads

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
