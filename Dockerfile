# ─── Stage 1: Build con Maven ────────────────────────────────────────────────
FROM maven:3.8-openjdk-11-slim AS build
WORKDIR /app
COPY pom.xml .
# Descarga dependencias primero (caching layer)
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

# ─── Stage 2: Deploy en Tomcat 9 ─────────────────────────────────────────────
FROM tomcat:9.0-jdk11-openjdk-slim
# Eliminar apps por defecto de Tomcat
RUN rm -rf /usr/local/tomcat/webapps/*
# Copiar el WAR generado como ROOT (url raíz: /)
COPY --from=build /app/target/ParkSmart-1.0-SNAPSHOT.war \
     /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
