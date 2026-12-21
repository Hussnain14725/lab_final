package edu.scd.resume.validation;

import edu.scd.resume.exception.InvalidCandidateException;
import edu.scd.resume.model.Candidate;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Validates candidate information. Collects every problem, then fails fast with one exception. */
public class CandidateValidator {

    public static final int MAX_NAME_LENGTH = 100;
    public static final int MIN_PHONE_DIGITS = 10;
    public static final int MAX_PHONE_DIGITS = 15;

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?\\d+$");

    public void validate(Candidate candidate) {
        if (candidate == null) {
            throw new InvalidCandidateException(null, "Candidate is missing");
        }
        List<String> problems = new ArrayList<>();
        if (isBlank(candidate.getId())) {
            problems.add("id is required");
        }
        checkName(candidate.getFullName(), problems);
        checkEmail(candidate.getEmail(), problems);
        checkPhone(candidate.getPhone(), problems);
        if (!problems.isEmpty()) {
            throw new InvalidCandidateException(candidate.getId(), "Invalid candidate: " + String.join("; ", problems));
        }
    }

    private static void checkName(String name, List<String> problems) {
        if (isBlank(name)) {
            problems.add("name is required");
        } else if (name.trim().length() > MAX_NAME_LENGTH) {
            problems.add("name longer than " + MAX_NAME_LENGTH + " characters");
        }
    }

    private static void checkEmail(String email, List<String> problems) {
        if (isBlank(email) || !EMAIL.matcher(email).matches()) {
            problems.add("valid email is required");
        }
    }

    private static void checkPhone(String phone, List<String> problems) {
        if (isBlank(phone) || !PHONE.matcher(phone).matches()) {
            problems.add("phone must contain digits only");
            return;
        }
        int digits = phone.startsWith("+") ? phone.length() - 1 : phone.length();
        if (digits < MIN_PHONE_DIGITS || digits > MAX_PHONE_DIGITS) {
            problems.add("phone must have " + MIN_PHONE_DIGITS + "-" + MAX_PHONE_DIGITS + " digits");
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
