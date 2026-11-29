# Build stage
FROM maven:3.9.11-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY ai-service/pom.xml ai-service/pom.xml
COPY ai-service/src ai-service/src

RUN mvn -f ai-service/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/ai-service/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]