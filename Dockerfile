# Dockerfile multi-stage: duas etapas, duas imagens.
#
# A primeira etapa usa o Maven para compilar e empacotar. A segunda copia
# apenas o .jar pronto para uma imagem que tem somente o Java de execucao
# (JRE). Assim o Maven, o codigo-fonte e o cache de dependencias NAO vao para
# a imagem final, que fica muito menor e com menos superficie de ataque.
#
# E tambem o que padroniza o ambiente: a mesma imagem roda igual na maquina do
# desenvolvedor, no runner do GitHub Actions e na Railway — some o "na minha
# maquina funciona".

# ---------------------------------------------------------------------------
# Etapa 1 - Construir a aplicacao
# ---------------------------------------------------------------------------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# O pom.xml e copiado sozinho, antes do codigo, de proposito: enquanto ele nao
# mudar, o Docker reaproveita a camada com as dependencias ja baixadas e o
# build fica bem mais rapido.
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
# -DskipTests aqui nao e descuido: os testes ja rodaram no pipeline de CI,
# antes de o deploy comecar. Roda-los de novo na imagem so atrasaria a subida.
RUN mvn clean package -DskipTests

# ---------------------------------------------------------------------------
# Etapa 2 - Executar a aplicacao
# ---------------------------------------------------------------------------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Glob em vez do nome fixo: o artefato e biblioteca-cloudtech-0.0.1-SNAPSHOT.jar
# (artifactId + version do pom). Com o nome escrito a mao, mudar a versao no
# pom quebraria o build da imagem.
COPY --from=build /app/target/*.jar app.jar

# Informativo. Quem manda de verdade e a variavel PORT da plataforma, lida
# pelo server.port=${PORT:8080} do application.properties.
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
