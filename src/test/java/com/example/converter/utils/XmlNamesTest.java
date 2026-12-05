package com.example.converter.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class XmlNamesTest {

    @Test
    void validNamesStayTheSame() {
        assertEquals("name", XmlNames.sanitize("name"));
        assertEquals("address.city", XmlNames.sanitize("address.city"));
        assertEquals("місто", XmlNames.sanitize("місто"));
    }

    @Test
    void invalidCharactersAreReplaced() {
        assertEquals("first_name", XmlNames.sanitize("first name"));
        assertEquals("tags_0_", XmlNames.sanitize("tags[0]"));
    }

    @Test
    void nameMustNotStartWithADigit() {
        assertEquals("_1st", XmlNames.sanitize("1st"));
        assertEquals("_-x", XmlNames.sanitize("-x"));
    }

    @Test
    void emptyNameGetsAPlaceholder() {
        assertEquals("_", XmlNames.sanitize(""));
    }
}
