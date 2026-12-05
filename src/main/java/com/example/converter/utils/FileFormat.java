package com.example.converter.utils;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

/** File formats the converter understands. The format is detected by the file extension. */
public enum FileFormat {
    JSON("json"),
    XML("xml"),
    CSV("csv");

    private final String extension;

    FileFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    /** Detects the format by the extension of the file name (case does not matter). */
    public static Optional<FileFormat> fromPath(Path path) {
        Path fileNamePart = path.getFileName();
        if (fileNamePart == null) {
            return Optional.empty();
        }
        String fileName = fileNamePart.toString();
        int dot = fileName.lastIndexOf('.');
        if (dot < 1 || dot == fileName.length() - 1) {
            return Optional.empty();
        }
        String extension = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        for (FileFormat format : values()) {
            if (format.extension.equals(extension)) {
                return Optional.of(format);
            }
        }
        return Optional.empty();
    }

    /** Human readable list of supported extensions, e.g. ".json, .xml, .csv". */
    public static String supportedExtensions() {
        StringBuilder result = new StringBuilder();
        for (FileFormat format : values()) {
            if (result.length() > 0) {
                result.append(", ");
            }
            result.append('.').append(format.extension);
        }
        return result.toString();
    }
}
