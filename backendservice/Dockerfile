# Use Eclipse Temurin OpenJDK 17 runtime
FROM eclipse-temurin:17-jre-jammy

ARG JAR_FILE=target/backendservice-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} /app/backendservice.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/backendservice.jar"]