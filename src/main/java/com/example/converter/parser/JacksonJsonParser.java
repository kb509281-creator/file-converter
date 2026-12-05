package com.example.converter.parser;

import com.example.converter.utils.ConversionException;
import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Adapter: reads JSON with the Jackson library. */
public class JacksonJsonParser implements Parser {

    private final ObjectMapper mapper;

    public JacksonJsonParser() {
        this(new ObjectMapper().enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS));
    }

    public JacksonJsonParser(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Object parse(String content) {
        if (content.isBlank()) {
            throw new ConversionException("The JSON file is empty.");
        }
        try {
            // maps become LinkedHashMap (the key order is kept), arrays become ArrayList
            return mapper.readValue(content, Object.class);
        } catch (JsonProcessingException e) {
            JsonLocation location = e.getLocation();
            String where = location == null
                    ? ""
                    : " (line " + location.getLineNr() + ", column " + location.getColumnNr() + ")";
            throw new ConversionException("The JSON file is not valid" + where
                    + ". Check for a missing quote, comma or bracket. Details: " + e.getOriginalMessage(), e);
        }
    }
}
