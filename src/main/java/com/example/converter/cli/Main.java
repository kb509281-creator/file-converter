package com.example.converter.cli;

import com.example.converter.convert.ConverterFacade;

/** Entry point: java -jar file-converter.jar --input input.json --output output.xml */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        int exitCode = new CliApplication(new ConverterFacade()).run(args, System.out, System.err);
        System.exit(exitCode);
    }
}
