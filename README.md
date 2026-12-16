# Delayed jobs with JobRunr

The **controller** schedules a job for a user and stores it in PostgreSQL.
The **processor** runs the job when it becomes due and logs the execution time.

Both services use the `UserJob` interface from the **common** library.

## Run locally

Use JDK 25, Maven and PostgreSQL. Set `spring.datasource` in each service's
`src/main/resources/application.yml` to point to the same database.

Build both services from the project root with `mvn clean package`.
Run each command in a separate terminal.

```sh
java -jar controller/target/controller-0.0.1-SNAPSHOT.jar
java -jar processor/target/processor-0.0.1-SNAPSHOT.jar
```

## Schedule a job

Schedule a job for user 42 with a 10-second delay.

```sh
curl -i -X POST 'http://localhost:8080/jobs?userId=42&delaySeconds=10'
```

The API returns `202 Accepted` with the job ID and scheduled time.
Track the job in the [JobRunr dashboard](http://localhost:8000).

Omit `delaySeconds` to use the controller's `jobs.default-delay` setting.
It defaults to `1h` and accepts values such as `10s`, `10m` or `2h`.
