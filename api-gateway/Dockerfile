FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace
# Copy pom.xml and source code
COPY api-gateway/pom.xml ./api-gateway/pom.xml
COPY api-gateway/src ./api-gateway/src
# Build the application
RUN cd api-gateway && mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create non-root user
RUN addgroup -S spring && adduser -S spring -G spring

# Copy JAR from build stage
COPY --from=build /workspace/api-gateway/target/api-gateway-*.jar app.jar
RUN chown spring:spring app.jar

USER spring:spring

EXPOSE 8090

ENTRYPOINT ["java", "-jar", "app.jar"]
