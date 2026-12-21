package edu.scd.resume.validation;

import edu.scd.resume.exception.InvalidCandidateException;
import edu.scd.resume.model.Candidate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CandidateValidatorTest {

    private final CandidateValidator validator = new CandidateValidator();

    private static Candidate candidate(String name, String email, String phone) {
        return new Candidate("C1", name, email, phone);
    }

    @Test
    @DisplayName("EP valid class: complete, well-formed candidate passes")
    void validCandidatePasses() {
        assertDoesNotThrow(() -> validator.validate(candidate("Ayesha Khan", "ayesha@mail.com", "03001234567")));
    }

    @Test
    void nullCandidateFailsFast() {
        assertThrows(InvalidCandidateException.class, () -> validator.validate(null));
    }

    @Nested
    @DisplayName("Name")
    class Name {
        @ParameterizedTest(name = "EP invalid: [{0}]")
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        void missingNameIsRejected(String name) {
            Candidate c = candidate(name, "a@b.com", "03001234567");
            assertThrows(InvalidCandidateException.class, () -> validator.validate(c));
        }

        @ParameterizedTest(name = "BVA length {0} -> valid={1}")
        @CsvSource({"1,true", "99,true", "100,true", "101,false"})
        void nameLengthBoundaries(int length, boolean valid) {
            Candidate c = candidate("a".repeat(length), "a@b.com", "03001234567");
            if (valid) {
                assertDoesNotThrow(() -> validator.validate(c));
            } else {
                assertThrows(InvalidCandidateException.class, () -> validator.validate(c));
            }
        }
    }

    @Nested
    @DisplayName("Email")
    class Email {
        @ParameterizedTest(name = "EP valid: {0}")
        @ValueSource(strings = {"a@b.com", "first.last+tag@uni.edu.pk"})
        void validEmails(String email) {
            assertDoesNotThrow(() -> validator.validate(candidate("Ali", email, "03001234567")));
        }

        @ParameterizedTest(name = "EP invalid: [{0}]")
        @NullAndEmptySource
        @ValueSource(strings = {"plain", "a@", "@b.com", "a@b", "a b@c.com"})
        void invalidEmails(String email) {
            Candidate c = candidate("Ali", email, "03001234567");
            assertThrows(InvalidCandidateException.class, () -> validator.validate(c));
        }
    }

    @Nested
    @DisplayName("Phone")
    class Phone {
        @ParameterizedTest(name = "BVA {0} digits -> valid={1}")
        @CsvSource({"9,false", "10,true", "11,true", "14,true", "15,true", "16,false"})
        void phoneDigitBoundaries(int digits, boolean valid) {
            Candidate c = candidate("Ali", "a@b.com", "3".repeat(digits));
            if (valid) {
                assertDoesNotThrow(() -> validator.validate(c));
            } else {
                assertThrows(InvalidCandidateException.class, () -> validator.validate(c));
            }
        }

        @ParameterizedTest(name = "EP invalid: [{0}]")
        @ValueSource(strings = {"0300-123456", "phone-number", "+"})
        void nonNumericPhoneIsRejected(String phone) {
            Candidate c = candidate("Ali", "a@b.com", phone);
            assertThrows(InvalidCandidateException.class, () -> validator.validate(c));
        }

        @Test
        void internationalPrefixIsAllowed() {
            assertDoesNotThrow(() -> validator.validate(candidate("Ali", "a@b.com", "+923001234567")));
        }
    }

    @Test
    void reportsAllProblemsInOneMessage() {
        Candidate c = new Candidate("C9", "", "bad", "12");
        InvalidCandidateException e = assertThrows(InvalidCandidateException.class, () -> validator.validate(c));
        assertTrue(e.getMessage().contains("name"));
        assertTrue(e.getMessage().contains("email"));
        assertTrue(e.getMessage().contains("phone"));
    }
}
