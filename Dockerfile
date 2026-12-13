# Stage 1: Build with Maven Wrapper + JDK 25
FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /workspace

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x ./mvnw && ./mvnw -B -DskipTests dependency:go-offline

COPY src src
RUN ./mvnw -B package -DskipTests

# Stage 2: Lightweight JRE 25 runtime with non-root user
FROM eclipse-temurin:25-jre-alpine AS runtime
RUN addgroup -S traceflow && adduser -S traceflow -G traceflow
WORKDIR /app

COPY --from=builder /workspace/target/*.jar /app/app.jar
RUN chown -R traceflow:traceflow /app

USER traceflow
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
