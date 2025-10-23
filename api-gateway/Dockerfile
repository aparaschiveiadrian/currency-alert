FROM openjdk:21-jdk-slim

WORKDIR /app

COPY api-gateway/target/api-gateway-*.jar app.jar

EXPOSE 8090

CMD ["java", "-jar", "app.jar"]
