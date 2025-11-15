# Stage 1: Build aplikácie s Maven
FROM maven:3.9-eclipse-temurin-17-alpine AS builder

WORKDIR /app

# Kopírovanie pom.xml pre dependency cache
COPY pom.xml .

# Stiahnutie dependencies (cache layer)
RUN mvn dependency:go-offline -B

# Kopírovanie zdrojového kódu
COPY src ./src

# Build aplikácie (skip tests pre production build)
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime s JRE
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Vytvorenie non-root usera pre security
RUN addgroup -S spring && adduser -S spring -G spring

# Inštalácia curl pre healthcheck
RUN apk add --no-cache curl

# Kopírovanie JAR z builder stage
COPY --from=builder /app/target/*.jar app.jar

# Zmena ownership
RUN chown spring:spring app.jar

# Switch na non-root user
USER spring:spring

# Exponovanie portu
EXPOSE 8080

# Healthcheck
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:8080/api/actuator/health || exit 1

# JVM options pre production
ENV JAVA_OPTS="-Xmx512m -Xms256m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# Spustenie aplikácie
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
