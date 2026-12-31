package matchtracker;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

// A clock the demo can move forward, so 90 minutes of football do not take 90 minutes to show.
// FEATURE: inheritance from a Java API class (java.time.Clock is abstract) and overriding its methods
final class DemoClock extends Clock {

    private final ZoneId zone;
    private Instant now;

    DemoClock(LocalDateTime start, ZoneId zone) {
        // this() - reuses the private constructor below
        this(start.atZone(zone).toInstant(), zone);
    }

    private DemoClock(Instant now, ZoneId zone) {
        this.now = now;
        this.zone = zone;
    }

    void advance(Duration amount) {
        now = now.plus(amount);
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId otherZone) {
        return new DemoClock(now, otherZone);
    }

    @Override
    public Instant instant() {
        return now;
    }
}
