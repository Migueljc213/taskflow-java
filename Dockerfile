# Multi-stage build: imagem de build separada da imagem final
# Reduz tamanho final e não expõe ferramentas de build em produção

# Stage 1: Build com Maven
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app

# Copia só o pom.xml primeiro para aproveitar cache Docker de dependências
COPY pom.xml .
RUN mvn dependency:go-offline -q || true

# Copia o código fonte e faz o build
COPY src ./src
RUN mvn clean package -DskipTests -q

# Stage 2: Imagem final mínima (apenas JRE)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Usuário não-root por segurança
RUN addgroup -S taskflow && adduser -S taskflow -G taskflow
USER taskflow

COPY --from=builder /app/target/taskflow-*.jar app.jar

EXPOSE 8080

# Flags JVM otimizadas para containers
ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-jar", "app.jar"]
