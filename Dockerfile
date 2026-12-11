# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY twd/pom.xml .
RUN mvn dependency:go-offline -B

COPY twd/src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN mkdir -p /app/uploads
COPY twd/uploads ./uploads
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -Duser.timezone=${APP_TIMEZONE:-Asia/Phnom_Penh} -Dserver.port=${PORT:-8080} -jar app.jar"]
