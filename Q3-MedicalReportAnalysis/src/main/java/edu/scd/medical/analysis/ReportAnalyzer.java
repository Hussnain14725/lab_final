package edu.scd.medical.analysis;

import edu.scd.medical.model.AnalysisResult;
import edu.scd.medical.model.MedicalReport;

/**
 * Abstraction for one report category. A new category is added by writing a new
 * implementation and registering it; no existing class has to change (Open/Closed).
 */
public interface ReportAnalyzer {

    String category();

    /** True when this analyzer recognises the report as belonging to its category. */
    boolean supports(MedicalReport report);

    AnalysisResult analyze(MedicalReport report);
}
