package edu.scd.resume.audit;

import java.util.List;

/** Records who was screened, what happened and why. */
public interface AuditTrail {

    void record(String candidateId, String action, String detail);

    List<AuditEvent> events();
}
