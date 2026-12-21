package edu.scd.medical.model;

/** File formats the upload module understands. */
public enum ReportFormat {
    /** "Key: value" lines. */
    TXT,
    /** "key,value" lines. */
    CSV,
    /** Simplified HL7 v2 observation segments: OBX|n|key|value */
    HL7
}
