FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
RUN ./mvnw dependency:go-offline -B
COPY src ./src
RUN ./mvnw package -DskipTests -B

FROM eclipse-temurin:21-jre
WORKDIR /app

# Create non-root user for security
RUN addgroup --system smartcampus && adduser --system --ingroup smartcampus smartcampus

COPY --from=build /app/target/*.jar app.jar

# Change ownership to non-root user
RUN chown smartcampus:smartcampus app.jar

# Switch to non-root user
USER smartcampus

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
