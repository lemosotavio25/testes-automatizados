# ---------- BUILD STAGE ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# 1️⃣ Copia apenas o pom.xml e baixa dependências (cache)
COPY pom.xml ./
RUN --mount=type=cache,target=/root/.m2 mvn -B -q -DskipTests dependency:go-offline

# 2️⃣ Copia o código-fonte e compila o projeto
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q -DskipTests package

# ---------- RUNTIME STAGE ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Define o profile ativo (ex: prod)
ENV SPRING_PROFILES_ACTIVE=prod
ENV LANG=C.UTF-8

# Copia o JAR final da etapa de build
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
