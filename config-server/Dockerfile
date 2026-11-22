# syntax=docker/dockerfile:1
# Stage 1: build the jar with Maven (no local Maven install needed)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests

# Stage 2: small runtime image
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/app.jar app.jar
EXPOSE 8888
ENTRYPOINT ["java", "-jar", "app.jar"]
