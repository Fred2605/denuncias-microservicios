# Una sola receta para los tres servicios: MODULO elige cuál se construye.
#   docker build --build-arg MODULO=denuncia-service -t denuncia-service .
# Compila con el JDK y ejecuta solo con el JRE.
FROM eclipse-temurin:21-jdk AS compilacion
ARG MODULO
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
COPY eureka-server/build.gradle eureka-server/
COPY api-gateway/build.gradle api-gateway/
COPY denuncia-service/build.gradle denuncia-service/
# La caché de Gradle se comparte entre las tres imágenes y entre compilaciones.
RUN --mount=type=cache,target=/root/.gradle \
    chmod +x gradlew && ./gradlew --no-daemon :${MODULO}:dependencies > /dev/null
COPY ${MODULO}/src ${MODULO}/src
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew --no-daemon :${MODULO}:bootJar -x test

FROM eclipse-temurin:21-jre
ARG MODULO
WORKDIR /app
RUN useradd --system --uid 1001 servicio
COPY --from=compilacion /app/${MODULO}/build/libs/${MODULO}.jar app.jar
USER servicio
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
