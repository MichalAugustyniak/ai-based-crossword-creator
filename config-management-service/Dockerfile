# Build stage
FROM maven:3.9.11-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY config-management-service/pom.xml config-management-service/pom.xml
COPY config-management-service/src config-management-service/src

RUN mvn -f config-management-service/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/config-management-service/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]