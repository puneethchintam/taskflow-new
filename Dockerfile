# Stage 1: Build the WAR file

FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .

COPY src ./src

RUN mvn clean package -DskipTests


# Stage 2: Deploy WAR on Tomcat

FROM tomcat:11.0-jdk17-temurin

COPY --from=build /app/target/taskflow-0.0.1-SNAPSHOT.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

CMD ["catalina.sh", "run"]