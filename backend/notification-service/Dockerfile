FROM eclipse-temurin:21-jre
WORKDIR /app
COPY notification-service/target/notification-service-0.1.0-SNAPSHOT.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
