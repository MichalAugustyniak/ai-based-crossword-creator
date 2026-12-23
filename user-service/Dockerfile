# Build stage
FROM maven:3.9.11-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml ./pom.xml

RUN mvn -B -ntp -N install -DskipTests

COPY service-starter/pom.xml service-starter/pom.xml
COPY service-starter/src service-starter/src

RUN mvn -B -ntp -f service-starter/pom.xml clean install -DskipTests

COPY user-service/pom.xml user-service/pom.xml
COPY user-service/src user-service/src

RUN mvn -B -ntp -f user-service/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/user-service/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
