## Multi-stage build for Spring Boot (Maven Wrapper)

FROM eclipse-temurin:25-jdk AS build

WORKDIR /workspace

# Copy Maven wrapper + pom first to maximize Docker layer caching
COPY mvnw pom.xml ./
COPY .mvn .mvn

# Pre-download dependencies (works even before copying source)
RUN chmod +x mvnw \
    && ./mvnw -q -DskipTests dependency:go-offline

# Copy sources
COPY src src

# Build the runnable jar
RUN ./mvnw -q -DskipTests package


FROM eclipse-temurin:25-jre

WORKDIR /app

# Copy the jar built in the previous stage
COPY --from=build /workspace/target/*.jar /app/app.jar

# Entrypoint reads Docker secret and exports SPRING_DATASOURCE_PASSWORD
COPY docker-entrypoint.sh /app/docker-entrypoint.sh
RUN chmod +x /app/docker-entrypoint.sh

EXPOSE 8080

ENTRYPOINT ["/app/docker-entrypoint.sh"]
