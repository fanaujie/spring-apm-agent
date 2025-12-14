# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build

# Copy parent pom and modules
COPY pom.xml .
COPY agent ./agent
COPY demo-app ./demo-app

# Build all modules
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the agent jar and demo-app jar
COPY --from=builder /build/agent/target/agent-1.0.0.jar /app/agent.jar
COPY --from=builder /build/demo-app/target/demo-app-1.0.0.jar /app/app.jar

EXPOSE 8080

# Run with javaagent
ENTRYPOINT ["java", "-javaagent:/app/agent.jar", "-jar", "/app/app.jar"]
