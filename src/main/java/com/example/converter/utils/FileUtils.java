package com.example.converter.utils;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Small helpers for reading and writing text files with clear error messages. */
public final class FileUtils {

    private static final char BOM = '\uFEFF';

    private FileUtils() {
    }

    /** Reads a UTF-8 text file. A BOM at the start of the file is removed. */
    public static String readText(Path path) {
        if (!Files.exists(path)) {
            throw new ConversionException("The input file '" + path + "' was not found. Check the path and try again.");
        }
        if (Files.isDirectory(path)) {
            throw new ConversionException("'" + path + "' is a folder, but a file is needed.");
        }
        if (!Files.isReadable(path)) {
            throw new ConversionException("The input file '" + path + "' cannot be read. Check the file permissions.");
        }
        try {
            String text = Files.readString(path, StandardCharsets.UTF_8);
            return !text.isEmpty() && text.charAt(0) == BOM ? text.substring(1) : text;
        } catch (CharacterCodingException e) {
            throw new ConversionException("The file '" + path + "' is not a valid UTF-8 text file.", e);
        } catch (IOException e) {
            throw new ConversionException("Could not read the file '" + path + "': " + e.getMessage(), e);
        }
    }

    /** Writes a UTF-8 text file. Missing parent folders are created. An existing file is overwritten. */
    public static void writeText(Path path, String content) {
        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ConversionException("Could not write the file '" + path + "': " + e.getMessage(), e);
        }
    }

    /** True if both paths point to the same file. */
    public static boolean isSameFile(Path first, Path second) {
        try {
            if (Files.exists(first) && Files.exists(second)) {
                return Files.isSameFile(first, second);
            }
        } catch (IOException e) {
            // fall through to the simple comparison below
        }
        return first.toAbsolutePath().normalize().equals(second.toAbsolutePath().normalize());
    }
}
