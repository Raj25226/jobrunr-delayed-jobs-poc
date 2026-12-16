package poc.processor;

import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class JobProcessor implements UserJob {
    private static final Logger log = LoggerFactory.getLogger(JobProcessor.class);

    @Override
    public void execute(String userId, String jobId, long dueMillis) {
        Instant actual = Instant.now();
        log.debug("event=job_started jobId={} scheduledFor={}", jobId, Instant.ofEpochMilli(dueMillis));
        log.info("event=job_executed jobId={} userId={} scheduledFor={} executedAt={} offsetMs={}",
                jobId, userId, Instant.ofEpochMilli(dueMillis), actual, actual.toEpochMilli() - dueMillis);
    }
}
