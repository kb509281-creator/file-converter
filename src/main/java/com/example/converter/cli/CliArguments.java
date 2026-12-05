package com.example.converter.cli;

import com.example.converter.utils.ConversionOptions;

import java.nio.file.Path;

/** Parsed command line arguments. */
public record CliArguments(Path input, Path output, ConversionOptions options, boolean helpRequested) {

    public static CliArguments help() {
        return new CliArguments(null, null, ConversionOptions.defaults(), true);
    }
}
