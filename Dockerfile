FROM eclipse-temurin:25-jdk AS builder
ENV TZ=Asia/Bangkok
WORKDIR /build
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/ src/
RUN MAVEN_OPTS="--enable-native-access=ALL-UNNAMED" sh ./mvnw -B -ntp clean package

FROM eclipse-temurin:25-jre
ENV TZ=Asia/Bangkok
RUN mkdir -p /apps-logs-service/smart-seaman-bos-api/logs \
    && ln -snf /usr/share/zoneinfo/$TZ /etc/localtime \
    && echo "$TZ" > /etc/timezone
COPY --from=builder /build/target/*.jar /app.jar
VOLUME /tmp
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
