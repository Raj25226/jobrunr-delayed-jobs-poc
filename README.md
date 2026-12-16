# User-specific delayed jobs

Two independent Spring Boot applications share a PostgreSQL database.

- `controller` receives POST /jobs and calls JobRunr through JobService.schedule.
  Its worker is disabled. The JobRunr dashboard runs here by default.
- `processor` runs JobProcessor.execute without an HTTP server.
  It polls every five seconds and picks up outstanding jobs after downtime.

The processor build also packages the UserJob interface in a small API JAR.
Maven includes it in the controller. Only the two executable JARs need deployment.

Use JDK 25 and Maven. Both applications default to localhost:5432/postgres
in their respective src/main/resources/application.yml files. For local testing
with the dedicated Compose database, run these commands in one shell.

```sh
docker compose up -d --wait
export SPRING_DATASOURCE_URL=jdbc:postgresql://127.0.0.1:55432/jobrunr
export SPRING_DATASOURCE_USERNAME=jobrunr
export SPRING_DATASOURCE_PASSWORD=local_poc
export JOBS_DEFAULT_DELAY=10m
mvn clean package
java -jar processor/target/processor-0.0.1-SNAPSHOT.jar &
worker=$!
java -jar controller/target/controller-0.0.1-SNAPSHOT.jar
```

After stopping the controller, use `kill "$worker"` to stop the processor.

In another terminal, schedule one job with the configured delay and one with an override.

```sh
curl -i -X POST 'http://127.0.0.1:8080/jobs?userId=42'
curl -i -X POST 'http://127.0.0.1:8080/jobs?userId=42&delaySeconds=10'
```

Each POST creates a separate JobRunr job in PostgreSQL before returning HTTP 202
with jobId, userId, requestedAt and scheduledFor. Use an opaque user ID of
1–128 letters (ASCII), digits or characters from `_.@-`. The local API trusts
the caller. Authenticate and authorize the user before exposing this endpoint.

Set `jobs.default-delay` in the controller YAML (default `1h`) or use JOBS_DEFAULT_DELAY
with values such as `10s`, `10m` or `2h`. The optional delaySeconds parameter
takes whole seconds. Supported delays range from one second to 365000 days.

Polling, load and downtime can delay execution.
JobProcessor.execute logs the user, job ID, scheduled time, actual time and
offset in milliseconds. Add idempotent business logic there because jobs can retry.

## Independent execution check

With both apps stopped and the dedicated Compose database running, run
`mvn clean package && bash verify.sh` (requires Python 3 and curl).
The script uses port 18087, checks invalid inputs and a two-hour default,
then stops the controller, starts the processor and verifies that a ten-second job runs for the correct
user at or after its due time. The two-hour test job remains scheduled.
See controller.log and processor.log. Run `docker compose down` to stop PostgreSQL.
The named volume retains jobs. Use separate database credentials outside local development.

## Trace a job

Search both services' console logs for the jobId returned by POST /jobs.
At INFO, the controller logs `job_scheduled` after JobRunr accepts the job.
The processor logs `job_executed` with the user ID and offsetMs (positive means late).
Use opaque user IDs because this value appears in logs.
Scheduling exceptions produce `job_schedule_failed` at ERROR with a stack trace.
Set `APP_LOG_LEVEL=DEBUG` to include `job_requested` and `job_started`.

After running verify.sh, replace JOB_ID below with the ID in the receipt.

```sh
grep -F 'jobId=JOB_ID ' controller.log processor.log
```
