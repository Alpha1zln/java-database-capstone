# ===================================================================
# STAGE 1: BUILD STAGE (Packs and compiles Java code into a .jar file)
# ===================================================================

# Pulls an official box that already has Maven and Java 17 Development Kit (JDK) to compile our code
FROM maven:3.9.9-eclipse-temurin-17 AS builder

# Sets "/app" as our working folder inside this temporary builder box
WORKDIR /app

# Copies only pom.xml first so Docker can cache (remember) downloaded Maven libraries for faster rebuilds
COPY pom.xml .

# Copies our entire Java source code and HTML/CSS/JS files into the builder box
COPY src ./src

# Compiles our project and packs it into one runnable .jar file (skipping tests for faster build)
RUN mvn clean package -DskipTests


# ===================================================================
# STAGE 2: RUNTIME STAGE (Small, lightweight box that only RUNS the app)
# ===================================================================

# Pulls a much smaller box containing only Java 17 Runtime (JRE) without heavy build tools
FROM eclipse-temurin:17.0.15_6-jre

# Sets "/app" as our working folder inside this final lightweight runtime box
WORKDIR /app

# Copies ONLY the finished .jar file from Stage 1 ("builder") into this small box as "app.jar"
COPY --from=builder /app/target/back-end-0.0.1-SNAPSHOT.jar app.jar

# Documents that our Spring Boot website listens for visitors on port 8080 inside the box
EXPOSE 8080

# Starts our Spring Boot application automatically as soon as this Docker container turns on
ENTRYPOINT ["java", "-jar", "app.jar"]
