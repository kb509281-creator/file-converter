package com.example.converter.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileUtilsTest {

    @TempDir
    Path tempDir;

    @Test
    void missingFileGivesFriendlyMessage() {
        ConversionException error = assertThrows(ConversionException.class,
                () -> FileUtils.readText(tempDir.resolve("nope.json")));

        assertTrue(error.getMessage().contains("was not found"));
    }

    @Test
    void folderInsteadOfFileIsRejected() {
        ConversionException error = assertThrows(ConversionException.class, () -> FileUtils.readText(tempDir));

        assertTrue(error.getMessage().contains("folder"));
    }

    @Test
    void byteOrderMarkIsRemoved() throws IOException {
        Path file = tempDir.resolve("bom.txt");
        Files.writeString(file, "\uFEFFhello");

        assertEquals("hello", FileUtils.readText(file));
    }

    @Test
    void invalidUtf8IsReported() throws IOException {
        Path file = tempDir.resolve("broken.txt");
        Files.write(file, new byte[]{(byte) 0xC3, (byte) 0x28});

        ConversionException error = assertThrows(ConversionException.class, () -> FileUtils.readText(file));

        assertTrue(error.getMessage().contains("UTF-8"));
    }

    @Test
    void writeCreatesMissingFolders() throws IOException {
        Path file = tempDir.resolve("a/b/out.txt");

        FileUtils.writeText(file, "text");

        assertEquals("text", Files.readString(file));
    }

    @Test
    void sameFileIsDetected() throws IOException {
        Path file = tempDir.resolve("one.txt");
        Files.writeString(file, "x");
        Path other = tempDir.resolve("two.txt");
        Files.writeString(other, "y");

        assertTrue(FileUtils.isSameFile(file, tempDir.resolve("./one.txt")));
        assertFalse(FileUtils.isSameFile(file, other));
    }
}
