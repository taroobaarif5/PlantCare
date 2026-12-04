FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package dependency:copy-dependencies

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/classes ./classes
COPY --from=build /build/target/dependency ./lib
ENV PORT=8080
EXPOSE 8080
CMD ["java","-Djava.awt.headless=true","-cp","classes:lib/*","com.plantcare.server.ApiServer"]
