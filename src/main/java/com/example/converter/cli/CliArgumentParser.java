package com.example.converter.cli;

import com.example.converter.utils.ConversionOptions;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Reads the command line. Options can be written as {@code --input file}, {@code -input file}
 * or {@code --input=file}.
 */
public final class CliArgumentParser {

    public static final String USAGE = String.join(System.lineSeparator(),
            "Usage: java -jar file-converter.jar --input <file> --output <file> [--csv-mapping <columns>]",
            "",
            "Converts a file between JSON, XML and CSV. The format is detected by the file extension.",
            "",
            "Options:",
            "  --input <file>           the file to read (.json, .xml or .csv)",
            "  --output <file>          the file to create (.json, .xml or .csv)",
            "  --csv-mapping <columns>  column names for a CSV file without a header row, e.g. id,name,age",
            "  -h, --help               show this help",
            "",
            "Examples:",
            "  java -jar file-converter.jar --input input.json --output output.xml",
            "  java -jar file-converter.jar --input people.csv --output people.json",
            "  java -jar file-converter.jar --input no-header.csv --output data.json --csv-mapping id,name,age");

    private static final Set<String> KNOWN_OPTIONS = Set.of("input", "output", "csv-mapping");

    private CliArgumentParser() {
    }

    public static CliArguments parse(String[] args) {
        String input = null;
        String output = null;
        String mapping = null;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.equals("-h") || arg.equals("--help")) {
                return CliArguments.help();
            }

            String option = arg;
            String value = null;
            int equalsSign = arg.indexOf('=');
            if (arg.startsWith("-") && equalsSign > 0) {
                option = arg.substring(0, equalsSign);
                value = arg.substring(equalsSign + 1);
            }

            String name = stripDashes(option);
            if (!option.startsWith("-") || !KNOWN_OPTIONS.contains(name)) {
                throw new CliUsageException("Unknown argument '" + arg + "'.");
            }
            if (value == null) {
                if (i + 1 >= args.length) {
                    throw new CliUsageException("The option '" + option + "' needs a value.");
                }
                value = args[++i];
            }
            if (value.isBlank()) {
                throw new CliUsageException("The option '" + option + "' cannot be empty.");
            }

            switch (name) {
                case "input" -> input = value;
                case "output" -> output = value;
                default -> mapping = value;
            }
        }

        if (input == null || output == null) {
            throw new CliUsageException("Both --input and --output are required.");
        }
        return new CliArguments(toPath(input), toPath(output), parseMapping(mapping), false);
    }

    private static String stripDashes(String option) {
        if (option.startsWith("--")) {
            return option.substring(2);
        }
        return option.startsWith("-") ? option.substring(1) : option;
    }

    private static Path toPath(String value) {
        try {
            return Path.of(value);
        } catch (InvalidPathException e) {
            throw new CliUsageException("'" + value + "' is not a valid file path.");
        }
    }

    private static ConversionOptions parseMapping(String mapping) {
        if (mapping == null) {
            return ConversionOptions.defaults();
        }
        List<String> columns = new ArrayList<>();
        for (String column : mapping.split(",", -1)) {
            String name = column.trim();
            if (name.isEmpty()) {
                throw new CliUsageException("The list of columns for --csv-mapping has an empty name. Example: id,name,age");
            }
            columns.add(name);
        }
        return new ConversionOptions(columns);
    }
}
