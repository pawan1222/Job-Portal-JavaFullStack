FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copy Maven wrapper + pom first so dependencies can be cached by Docker layers.
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
COPY mvnw.cmd .

RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline

# Copy source and build the runnable Spring Boot jar.
COPY src src

RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy the fat jar built in the first stage.
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# Container starts the gateway on port 8080.
ENTRYPOINT ["java", "-jar", "app.jar"]
