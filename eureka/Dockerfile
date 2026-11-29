# Build stage
FROM maven:3.9.11-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY eureka/pom.xml eureka/pom.xml
COPY eureka/src eureka/src

RUN mvn -f eureka/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/eureka/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]