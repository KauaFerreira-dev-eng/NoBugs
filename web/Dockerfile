# ---------- Etapa 1: compilar o projeto ----------
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# Copia primeiro o Maven e o pom.xml, para o cache do Docker não baixar tudo de novo a cada mudança no código
COPY mvnw pom.xml ./
COPY .mvn .mvn
# Arquivos salvos no Windows usam CRLF, e isso quebra o script no Linux
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

COPY src src
RUN ./mvnw -B -q -DskipTests package

# ---------- Etapa 2: rodar a aplicação (imagem menor, só com o Java necessário) ----------
FROM eclipse-temurin:25-jre
WORKDIR /app

# Não roda como administrador do contêiner
RUN useradd --system --create-home nobugs \
 && mkdir -p /app/data \
 && chown -R nobugs:nobugs /app
COPY --from=build /app/target/nobugs-*.jar app.jar

USER nobugs

# O banco H2 é gravado em ./data. Para persistir os dados, anexe um Railway Volume montado em /app/data (configurado no painel da Railway).
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
