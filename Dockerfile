# Estágio 1: Compilação (usa Gradle para gerar o Fat JAR)
FROM gradle:8.10-jdk21 AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew
RUN ./gradlew buildFatJar -x test --no-daemon

# Estágio 2: Execução (imagem mínima apenas com Java Runtime)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copia o arquivo -all.jar gerado pelo plugin do Ktor
COPY --from=build /app/build/libs/*-all.jar app.jar

# Limita a memória RAM da JVM para não estourar os 512 MB do Render
ENTRYPOINT ["java", "-Xmx384m", "-Xms128m", "-jar", "app.jar"]