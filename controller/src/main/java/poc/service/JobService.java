package poc.service;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.jobrunr.scheduling.JobScheduler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import poc.common.Constants;
import poc.processor.UserJob;

@Slf4j
@Service
public class JobService {
    private final JobScheduler jobScheduler;
    private final Duration defaultDelay;

    public JobService(JobScheduler jobScheduler,
                     @Value("${jobs.default-delay}") Duration defaultDelay) {
        this.jobScheduler = jobScheduler;
        validateDelay(defaultDelay);
        this.defaultDelay = defaultDelay;
    }

    public Receipt schedule(String userId) {
        return schedule(userId, defaultDelay);
    }

    public Receipt schedule(String userId, Duration delay) {
        validateDelay(delay);
        UUID jobId = UUID.randomUUID();
        Instant requestedAt = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Instant scheduledFor = requestedAt.plus(delay);
        String key = jobId.toString();
        long dueMillis = scheduledFor.toEpochMilli();
        log.debug("event=job_requested jobId={} delayMs={}", jobId, delay.toMillis());
        try {
            jobScheduler.schedule(jobId, scheduledFor, (UserJob job) -> job.execute(userId, key, dueMillis));
        } catch (RuntimeException ex) {
            log.error("event=job_schedule_failed jobId={} scheduledFor={}",
                    jobId, scheduledFor.atZone(Constants.IST).toOffsetDateTime(), ex);
            throw ex;
        }
        log.info("event=job_scheduled jobId={} requestedAt={} scheduledFor={} delayMs={}",
                jobId, requestedAt.atZone(Constants.IST).toOffsetDateTime(),
                scheduledFor.atZone(Constants.IST).toOffsetDateTime(), delay.toMillis());
        return new Receipt(jobId, userId, requestedAt, scheduledFor);
    }

    private static void validateDelay(Duration delay) {
        if (delay.compareTo(Constants.MIN_DELAY) < 0 || delay.compareTo(Constants.MAX_DELAY) > 0) {
            throw new IllegalArgumentException("Delay must be between "
                     + Constants.MIN_DELAY.toSeconds() + " second and " + Constants.MAX_DELAY);
        }
    }

    public record Receipt(UUID jobId, String userId, Instant requestedAt, Instant scheduledFor) {}
}
