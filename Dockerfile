FROM maven:3.9-eclipse-temurin-21 AS compilacion
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src src
# Los tests necesitan una base de datos y ya se ejecutan en el CI
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=compilacion /app/target/*.jar app.jar
EXPOSE 8080
# El plan gratuito tiene 512 MB
CMD ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]
