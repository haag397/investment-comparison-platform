FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
COPY target/investment-hindsight-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
