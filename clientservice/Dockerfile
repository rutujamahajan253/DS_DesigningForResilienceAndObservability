FROM eclipse-temurin:17-jre-jammy
ARG JAR_FILE=target/clientservice-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} /app/clientservice.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/clientservice.jar"]