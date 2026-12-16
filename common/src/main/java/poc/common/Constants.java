package poc.common;

import java.time.Duration;
import java.time.ZoneId;

public final class Constants {
    public static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    public static final Duration MIN_DELAY = Duration.ofSeconds(1);
    public static final Duration MAX_DELAY = Duration.ofDays(365_000);

    private Constants() {}
}
