# Fase 1: Construcción optimizada con Maven
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
# Descargar dependencias para aprovechar la caché de Docker y acelerar el proceso
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Fase 2: Servidor de producción Tomcat 10
FROM tomcat:10.1-jdk17-openjdk-slim
# Eliminar las aplicaciones por defecto de Tomcat por seguridad
RUN rm -rf /usr/local/tomcat/webapps/*
# Copiar el empaquetable .war generado en la fase de build como la aplicación raíz (ROOT.war)
COPY --from=build /app/target/olimpiadas-peru.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]