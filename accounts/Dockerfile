# Runs the jar that Maven built: run `mvnw clean package` before `docker build`.

# Java 21 runtime only (no compiler needed to run a jar), from Eclipse Temurin
FROM eclipse-temurin:21-jre

LABEL maintainer="Nagarjun"

# Copy the executable Spring Boot jar into the image
COPY target/accounts-0.0.1-SNAPSHOT.jar accounts-0.0.1-SNAPSHOT.jar

# Start the application
ENTRYPOINT ["java", "-jar", "accounts-0.0.1-SNAPSHOT.jar"]
