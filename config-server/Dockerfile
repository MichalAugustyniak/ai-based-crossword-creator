# Build stage
FROM maven:3.9.11-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY config-server/pom.xml config-server/pom.xml
COPY config-server/src config-server/src

RUN mvn -f config-server/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/config-server/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]