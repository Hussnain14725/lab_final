package edu.scd.resume.parser;

import edu.scd.resume.exception.IncompleteResumeException;
import edu.scd.resume.model.ParsedResume;
import edu.scd.resume.model.Qualification;
import edu.scd.resume.model.Resume;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Parses resumes made of "Section: value" lines, e.g.
 * <pre>
 * Skills: Java, SQL, Spring
 * Experience: 4
 * Education: MS
 * </pre>
 */
public class SectionResumeParser implements ResumeParser {

    static final String SKILLS = "skills";
    static final String EXPERIENCE = "experience";
    static final String EDUCATION = "education";

    @Override
    public ParsedResume parse(String candidateId, Resume resume) {
        Map<String, String> sections = readSections(resume.content());
        String skills = require(sections, SKILLS, candidateId);
        int years = parseYears(require(sections, EXPERIENCE, candidateId), candidateId);
        Qualification qualification = Qualification.parse(sections.get(EDUCATION));
        return new ParsedResume(splitSkills(skills), years, qualification);
    }

    private static Map<String, String> readSections(String content) {
        Map<String, String> sections = new HashMap<>();
        for (String line : content.split("\\R")) {
            int colon = line.indexOf(':');
            if (colon > 0) {
                sections.put(line.substring(0, colon).trim().toLowerCase(Locale.ROOT), line.substring(colon + 1).trim());
            }
        }
        return sections;
    }

    private static String require(Map<String, String> sections, String name, String candidateId) {
        String value = sections.get(name);
        if (value == null || value.isBlank()) {
            throw new IncompleteResumeException(candidateId, "Resume is missing the '" + name + "' section");
        }
        return value;
    }

    private static int parseYears(String raw, String candidateId) {
        int years;
        try {
            years = Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new IncompleteResumeException(candidateId, "Experience is not a number: '" + raw + "'", e);
        }
        if (years < 0) {
            throw new IncompleteResumeException(candidateId, "Experience cannot be negative: " + raw);
        }
        return years;
    }

    private static Set<String> splitSkills(String raw) {
        return Arrays.stream(raw.split(","))
                .map(s -> s.trim().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }
}
