package poc.controller;

import java.time.Duration;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import poc.common.Constants;
import poc.service.JobService;
import poc.service.JobService.Receipt;

@RestController
public class JobController {
    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping("/jobs")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Receipt schedule(@RequestParam String userId,
                            @RequestParam(required = false) Long delaySeconds) {

        if (delaySeconds == null) {
            return jobService.schedule(userId);
        }
        if (delaySeconds < Constants.MIN_DELAY.toSeconds() || delaySeconds > Constants.MAX_DELAY.toSeconds()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Delay outside supported range");
        }
        return jobService.schedule(userId, Duration.ofSeconds(delaySeconds));
    }
}
