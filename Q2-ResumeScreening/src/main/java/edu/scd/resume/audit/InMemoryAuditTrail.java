package edu.scd.resume.audit;

import java.time.Clock;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

/** Thread-safe audit trail that keeps events in memory and also writes them to the log. */
public class InMemoryAuditTrail implements AuditTrail {

    private static final Logger LOG = Logger.getLogger("audit");

    private final List<AuditEvent> events = new CopyOnWriteArrayList<>();
    private final Clock clock;

    public InMemoryAuditTrail() {
        this(Clock.systemUTC());
    }

    public InMemoryAuditTrail(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void record(String candidateId, String action, String detail) {
        AuditEvent event = new AuditEvent(clock.instant(), candidateId, action, detail);
        events.add(event);
        LOG.fine(event::toString);
    }

    @Override
    public List<AuditEvent> events() {
        return List.copyOf(events);
    }
}
