package com.example.converter.utils;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileFormatTest {

    @Test
    void detectsFormatByExtension() {
        assertEquals(Optional.of(FileFormat.JSON), FileFormat.fromPath(Path.of("data.json")));
        assertEquals(Optional.of(FileFormat.XML), FileFormat.fromPath(Path.of("folder/data.xml")));
        assertEquals(Optional.of(FileFormat.CSV), FileFormat.fromPath(Path.of("data.csv")));
    }

    @Test
    void extensionCaseDoesNotMatter() {
        assertEquals(Optional.of(FileFormat.JSON), FileFormat.fromPath(Path.of("DATA.JSON")));
    }

    @Test
    void unknownOrMissingExtensionGivesEmptyResult() {
        assertTrue(FileFormat.fromPath(Path.of("data.txt")).isEmpty());
        assertTrue(FileFormat.fromPath(Path.of("data")).isEmpty());
        assertTrue(FileFormat.fromPath(Path.of("data.")).isEmpty());
        assertTrue(FileFormat.fromPath(Path.of(".json")).isEmpty());
    }

    @Test
    void listsSupportedExtensions() {
        assertEquals(".json, .xml, .csv", FileFormat.supportedExtensions());
    }
}
