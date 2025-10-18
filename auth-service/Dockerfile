FROM maven:3.9-eclipse-temurin-21-alpine AS jwt-lib-build
WORKDIR /workspace
# Build jwt-security-lib
COPY jwt-security-lib/pom.xml ./jwt-security-lib/pom.xml
COPY jwt-security-lib/src ./jwt-security-lib/src
RUN cd jwt-security-lib && mvn clean install -DskipTests

FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace
COPY --from=jwt-lib-build /root/.m2/repository/dev/adrianaparaschivei/jwt-security-lib /root/.m2/repository/dev/adrianaparaschivei/jwt-security-lib
# Build auth-service
COPY auth-service/pom.xml ./auth-service/pom.xml
COPY auth-service/src ./auth-service/src
RUN cd auth-service && mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Create non-root user
RUN addgroup -S spring && adduser -S spring -G spring

# Copy JAR from build stage
COPY --from=build /workspace/auth-service/target/auth-service-*.jar app.jar
RUN chown spring:spring app.jar

USER spring:spring

ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC"

EXPOSE 8081

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
