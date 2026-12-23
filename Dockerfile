# Stage 1: Build the WAR file
FROM eclipse-temurin:17-jdk AS builder

WORKDIR /build

# Copy Maven Wrapper and project configuration
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Download Maven and cache dependencies
RUN chmod +x mvnw \
    && ./mvnw -B dependency:go-offline

# Copy application source code
COPY src ./src

# Build the WAR file
RUN ./mvnw -B clean package -DskipTests


# Stage 2: Deploy WAR on Tomcat
FROM tomcat:11.0-jre17-temurin

WORKDIR /usr/local/tomcat

# Create non-root user and group
RUN groupadd --system appgroup \
    && useradd --system \
       --gid appgroup \
       --no-create-home appuser

# Copy WAR file from the build stage
COPY --from=builder /build/target/taskflow.war \
    /usr/local/tomcat/webapps/ROOT.war

# Configure Tomcat directory permissions
RUN chown -R appuser:appgroup \
    /usr/local/tomcat/webapps \
    /usr/local/tomcat/logs \
    /usr/local/tomcat/temp \
    /usr/local/tomcat/work

# Run Tomcat as non-root user
USER appuser

# JVM memory configuration
ENV CATALINA_OPTS="-Xms128m -Xmx512m"

EXPOSE 8080

CMD ["catalina.sh", "run"]