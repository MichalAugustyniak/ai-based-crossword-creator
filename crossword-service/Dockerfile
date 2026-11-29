# Build stage
FROM maven:3.9.11-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY crossword-service/pom.xml crossword-service/pom.xml
COPY crossword-service/src crossword-service/src

RUN mvn -f crossword-service/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/crossword-service/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]