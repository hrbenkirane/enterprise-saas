# =============================================================
# Stage 1: Build with Maven
# =============================================================
FROM eclipse-temurin:17-jdk AS builder

WORKDIR /app

# Copy pom.xml first for dependency caching
COPY pom.xml .

# Download dependencies (cached unless pom.xml changes)
RUN apt-get update && apt-get install -y maven && \
    mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN mvn package -DskipTests -B

# =============================================================
# Stage 2: Runtime with Open Liberty
# =============================================================
FROM icr.io/appcafe/open-liberty:kernel-slim-java17-openj9-ubi

# Copy Liberty configuration
COPY --chown=1001:0 src/main/liberty/config/server.xml /config/server.xml

# Install required Liberty features
RUN features.sh

# Copy the WAR file from the build stage
COPY --from=builder --chown=1001:0 /app/target/*.war /config/apps/inventory.war

# Configure Liberty
RUN configure.sh

# Expose HTTP and HTTPS ports
EXPOSE 9080 9443

# Health check endpoint
HEALTHCHECK --interval=30s --timeout=10s --retries=3 --start-period=60s \
  CMD curl -f http://localhost:9080/health || exit 1
