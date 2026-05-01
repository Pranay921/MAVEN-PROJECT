# ========================================
# Multi-stage Dockerfile for DevOps Multi-Tool
# ========================================

# ---- Stage 1: Build with Maven ----
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy pom.xml first to cache dependency downloads
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src ./src
RUN mvn clean package -DskipTests -B

# ---- Stage 2: Runtime ----
FROM eclipse-temurin:17-jre-jammy

# Install JavaFX and GUI dependencies required for X11 forwarding
RUN apt-get update && apt-get install -y \
    libgl1-mesa-glx \
    libgtk-3-0 \
    libxtst6 \
    libxxf86vm1 \
    libgl1-mesa-dri \
    xdg-utils \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy the fat JAR from the builder stage
COPY --from=builder /app/target/multitool-1.0-SNAPSHOT.jar app.jar

# Set environment variable for display (X11 forwarding)
ENV DISPLAY=:0

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
