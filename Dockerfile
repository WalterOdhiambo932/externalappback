#FROM eclipse-temurin:21-jdk-alpine
#VOLUME /tmp
#COPY target/*.jar app.jar
#ENTRYPOINT ["java","-jar","/app.jar"]


# Stage 1: Build (The "Heavy" part with Maven and Java)
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
ENV MAVEN_OPTS="-Djava.net.preferIPv4Stack=true -Dsun.net.client.defaultConnectTimeout=60000 -Dsun.net.client.defaultReadTimeout=60000"
RUN mvn clean package -DskipTests

# Stage 2: Runtime (The "Slim" part for production)
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
# We copy the JAR from the 'build' stage above
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
