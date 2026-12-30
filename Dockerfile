
# Stage 1: Build the application
FROM maven:3.9.16-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src
COPY frontend ./frontend

RUN mvn -B -DskipTests clean package

# Stage 2: Run the application
FROM eclipse-temurin:25-jre

WORKDIR /app

# Create resume storage directory
RUN mkdir -p /app/uploads/resumes

# Copy executable JAR
COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar app.jar

# Activate deployment profile
ENV SPRING_PROFILES_ACTIVE=deploy

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
