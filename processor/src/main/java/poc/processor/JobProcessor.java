package poc.processor;

import java.time.Instant;
import java.time.OffsetDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import poc.common.Constants;

@Slf4j
@Component
public class JobProcessor implements UserJob {
    @Override
    public void execute(String userId, String jobId, long dueMillis) {
        Instant actual = Instant.now();
        OffsetDateTime scheduledFor = OffsetDateTime.ofInstant(Instant.ofEpochMilli(dueMillis), Constants.IST);
        log.debug("event=job_started jobId={} scheduledFor={}", jobId, scheduledFor);
        log.info("event=job_executed jobId={} userId={} scheduledFor={} executedAt={} offsetMs={}",
                jobId, userId, scheduledFor, actual.atZone(Constants.IST).toOffsetDateTime(),
                actual.toEpochMilli() - dueMillis);
    }
}
