# ---- Build Stage ----
# Uses Maven + JDK 17 to compile and package the application
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

# Install unzip for Maven wrapper archive extraction
RUN apt-get update && apt-get install -y --no-install-recommends unzip && rm -rf /var/lib/apt/lists/*

# Copy Maven wrapper and pom.xml first (for Docker layer caching)
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

# Download dependencies (cached unless pom.xml changes)
RUN ./mvnw dependency:go-offline -B

# Copy source code and build (skip tests — they ran in CI)
COPY src/ src/
RUN ./mvnw -B -DskipTests package

# ---- Runtime Stage ----
# Uses a slim JRE image for the final container
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the built jar from the build stage
COPY --from=build /app/target/student-mark-management-0.0.1-SNAPSHOT.jar app.jar

# The app reads PORT from the environment (default 8080)
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
