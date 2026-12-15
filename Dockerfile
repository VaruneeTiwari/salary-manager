# --- 1. Build the Angular UI ---
FROM node:20 AS ui
WORKDIR /ui
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ .
RUN npx ng build --configuration production

# --- 2. Build the Spring Boot jar (UI is served from static resources) ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY backend/pom.xml .
RUN mvn -q dependency:go-offline
COPY backend/src src
COPY --from=ui /ui/dist/frontend/browser src/main/resources/static
RUN mvn -q package -DskipTests

# --- 3. Slim runtime image ---
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/salary-manager-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
