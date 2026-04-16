FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY pom.xml . 
COPY src/ .src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd -r spring && useradd -r -g spring spring
COPY --from=build /app/target/*.jar app.jar
RUN chown spring:spring app.jar
USER spring 
ENTRYPOINT ["java", "-jar" "app.jar"]

