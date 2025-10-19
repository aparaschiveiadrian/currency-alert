FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY rate-service/pom.xml .
RUN mvn dependency:go-offline -B || true
COPY rate-service/src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /app/target/rate-service-*.jar app.jar
RUN chown spring:spring app.jar
USER spring:spring
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC"
EXPOSE 8083
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8083/actuator/health || exit 1
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]