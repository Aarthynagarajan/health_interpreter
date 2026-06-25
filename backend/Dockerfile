# Multi-stage Dockerfile for Spring Boot Application

# Stage 1: Build the application
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
# Download dependencies for caching
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn package -DskipTests

# Stage 2: Create runtime image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/interpreter-0.0.1-SNAPSHOT.jar app.jar

# Safe JVM tuning for memory constrained environments (Render, Railway, etc.)
ENV JAVA_OPTS="-XX:+UseG1GC -XX:+UseStringDeduplication -Xms256m -Xmx512m"
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
