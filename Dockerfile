
FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY src/ src/
COPY lib/ lib/

RUN mkdir out

RUN javac -cp "lib/*" -d out src/*.java

CMD ["java", "-cp", "out:lib/*", "Main"]
