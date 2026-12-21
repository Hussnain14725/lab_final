package edu.scd.resume.model;

import java.nio.charset.StandardCharsets;

/** An uploaded resume: file name plus its extracted text. */
public record Resume(String fileName, String content) {

    public int sizeInBytes() {
        return content == null ? 0 : content.getBytes(StandardCharsets.UTF_8).length;
    }
}
