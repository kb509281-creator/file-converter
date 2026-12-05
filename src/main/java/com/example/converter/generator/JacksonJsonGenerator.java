package com.example.converter.generator;

import com.example.converter.utils.ConversionException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Adapter: writes pretty printed JSON with the Jackson library. */
public class JacksonJsonGenerator implements Generator {

    private final ObjectMapper mapper;

    public JacksonJsonGenerator() {
        this(new ObjectMapper());
    }

    public JacksonJsonGenerator(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public String generate(Object data) {
        DefaultPrettyPrinter printer = new DefaultPrettyPrinter();
        // every array item on its own line
        printer.indentArraysWith(DefaultIndenter.SYSTEM_LINEFEED_INSTANCE);
        try {
            return mapper.writer(printer).writeValueAsString(data) + System.lineSeparator();
        } catch (JsonProcessingException e) {
            throw new ConversionException("Could not create the JSON: " + e.getOriginalMessage(), e);
        }
    }
}
