FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
ARG SERVICE
COPY --from=build /app/${SERVICE}/target/*.jar /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
