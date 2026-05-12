# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY eureka-service/pom.xml eureka-service/
COPY api-gateway/pom.xml api-gateway/
COPY auth-service/pom.xml auth-service/
COPY resume-service/pom.xml resume-service/
COPY feedback-service/pom.xml feedback-service/
COPY jobmatch-service/pom.xml jobmatch-service/
COPY notification-service/pom.xml notification-service/
RUN mvn dependency:go-offline -pl eureka-service -am -q || true
COPY eureka-service/src eureka-service/src
RUN mvn clean package -pl eureka-service -am -DskipTests -q

# Stage 2: Run
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/eureka-service/target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
