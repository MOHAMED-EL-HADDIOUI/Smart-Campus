# Multi-stage build for security and size optimization
# Stage 1: Build
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# The Maven wrapper needs curl to download Maven on first run
RUN apk add --no-cache curl

# Copy Maven wrapper and pom.xml
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Download dependencies (cached layer)
RUN chmod +x ./mvnw && ./mvnw dependency:go-offline -B

# Copy source code
COPY src src

# Build application
RUN chmod +x ./mvnw && ./mvnw clean package -DskipTests -B

# Stage 2: Runtime (lightweight Alpine JRE; includes busybox wget for healthchecks)
FROM eclipse-temurin:21-jre-alpine

# Copy only the JAR file
COPY --from=builder /app/target/*.jar /app/app.jar

# Run as non-root user (nobody, UID 65534, ships with Alpine)
USER nobody

# Expose port
EXPOSE 8080

# Health check (busybox wget ships with Alpine)
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget -q -O /dev/null http://localhost:8080/api/health/liveness || exit 1

# Start application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
