
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B -DskipTests package


FROM eclipse-temurin:21-jre

WORKDIR /app

RUN useradd --system --uid 10001 spring \
    && mkdir -p /app/uploads/images/empleados \
    && chown -R spring:spring /app/uploads

COPY --from=build /app/target/*.jar app.jar

USER spring

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
