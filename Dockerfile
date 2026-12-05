# Central OTP Service image (NFR-DEP-001). One artifact, role chosen at run time by OTP_ROLE.
# Base image tags are floating minor/major tags for P0; production pins digests (docs/versions.md).
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw -B -q dependency:go-offline
COPY src/ src/
RUN ./mvnw -B -q -DskipTests package

FROM eclipse-temurin:21-jre
RUN groupadd --system otp && useradd --system --gid otp --no-create-home otp
WORKDIR /app
COPY --from=build /build/target/otp-service.jar /app/otp-service.jar
USER otp
# Management (health, metrics) listens on all container interfaces; it must stay on the internal network only.
ENV OTP_MANAGEMENT_BIND=0.0.0.0
EXPOSE 8080 8081
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/otp-service.jar"]
