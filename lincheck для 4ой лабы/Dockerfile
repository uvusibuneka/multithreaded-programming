FROM gradle:8.5-jdk17

WORKDIR /home/gradle/project

COPY build.gradle settings.gradle* ./

COPY src ./src

CMD ["gradle", "clean", "test", "--no-daemon"]
