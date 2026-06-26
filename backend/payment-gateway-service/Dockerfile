FROM eclipse-temurin:21-jre
WORKDIR /app
COPY payment-gateway-service/target/payment-gateway-service-0.1.0-SNAPSHOT.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
