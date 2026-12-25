FROM eclipse-temurin:17-jdk AS build
COPY java /src
RUN javac -d /out /src/*.java

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /out out
COPY ui ui
CMD ["java", "-cp", "out", "Server"]
