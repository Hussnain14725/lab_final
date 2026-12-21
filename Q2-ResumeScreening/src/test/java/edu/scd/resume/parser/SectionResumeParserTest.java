package edu.scd.resume.parser;

import edu.scd.resume.exception.IncompleteResumeException;
import edu.scd.resume.model.ParsedResume;
import edu.scd.resume.model.Qualification;
import edu.scd.resume.model.Resume;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SectionResumeParserTest {

    private final SectionResumeParser parser = new SectionResumeParser();

    private ParsedResume parse(String text) {
        return parser.parse("C1", new Resume("cv.txt", text));
    }

    @Test
    void parsesAllSections() {
        ParsedResume r = parse("Name: Ali\nSkills: Java, SQL , spring\nExperience: 4\nEducation: M.S.");
        assertEquals(Set.of("java", "sql", "spring"), r.skills());
        assertEquals(4, r.yearsOfExperience());
        assertEquals(Qualification.MS, r.qualification());
    }

    @Test
    void sectionNamesAreCaseInsensitiveAndWindowsLineEndingsWork() {
        ParsedResume r = parse("SKILLS: Java\r\nexperience: 0");
        assertEquals(0, r.yearsOfExperience());
        assertEquals(Qualification.NONE, r.qualification());
    }

    @Test
    void missingSkillsSectionIsIncomplete() {
        assertThrows(IncompleteResumeException.class, () -> parse("Experience: 4"));
    }

    @Test
    void missingExperienceSectionIsIncomplete() {
        assertThrows(IncompleteResumeException.class, () -> parse("Skills: Java"));
    }

    @ParameterizedTest(name = "invalid experience: [{0}]")
    @ValueSource(strings = {"four", "-1", "3.5", " "})
    void invalidExperienceIsIncomplete(String experience) {
        assertThrows(IncompleteResumeException.class, () -> parse("Skills: Java\nExperience: " + experience));
    }
}
