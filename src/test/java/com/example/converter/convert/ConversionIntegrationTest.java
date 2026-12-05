package com.example.converter.convert;

import com.example.converter.generator.JacksonJsonGenerator;
import com.example.converter.parser.DomXmlParser;
import com.example.converter.parser.JacksonJsonParser;
import com.example.converter.utils.ConversionException;
import com.example.converter.utils.ConversionOptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Runs all six conversion directions with real files and the real libraries. */
class ConversionIntegrationTest {

    private static final String PEOPLE_JSON = """
            [
              {"id": 1, "name": "Anna", "address": {"city": "Kyiv"}},
              {"id": 2, "name": "Ola", "address": {"city": "Lviv"}}
            ]
            """;

    private static final String PEOPLE_XML = """
            <people>
              <person><name>Anna</name><age>30</age></person>
              <person><name>Ola</name><age>25</age></person>
            </people>
            """;

    private static final String PEOPLE_CSV = "id,name\n1,Anna\n2,Ola\n";

    @TempDir
    Path tempDir;

    private final ConverterFacade facade = new ConverterFacade();

    private Path file(String name, String content) throws IOException {
        Path path = tempDir.resolve(name);
        Files.writeString(path, content);
        return path;
    }

    private String convert(Path input, String outputName) throws IOException {
        Path output = tempDir.resolve(outputName);
        facade.convert(input, output, ConversionOptions.defaults());
        return Files.readString(output);
    }

    @Test
    void jsonToXml() throws IOException {
        String xml = convert(file("people.json", "{\"person\": {\"name\": \"Anna\", \"age\": 30}}"), "out.xml");

        assertEquals(Map.of("person", Map.of("name", "Anna", "age", "30")), new DomXmlParser().parse(xml));
    }

    @Test
    void xmlToJson() throws IOException {
        String json = convert(file("person.xml", "<person id=\"7\"><name>Anna</name></person>"), "out.json");

        assertEquals(Map.of("person", Map.of("@id", "7", "name", "Anna")), new JacksonJsonParser().parse(json));
    }

    @Test
    void csvToJson() throws IOException {
        String json = convert(file("people.csv", PEOPLE_CSV), "out.json");

        assertEquals(List.of(Map.of("id", "1", "name", "Anna"), Map.of("id", "2", "name", "Ola")),
                new JacksonJsonParser().parse(json));
    }

    @Test
    void jsonToCsv() throws IOException {
        String csv = convert(file("people.json", PEOPLE_JSON), "out.csv");

        assertEquals("id,name,address.city\n1,Anna,Kyiv\n2,Ola,Lviv\n", csv);
    }

    @Test
    void csvToXml() throws IOException {
        String xml = convert(file("people.csv", "name,age\nAnna,30\n"), "out.xml");

        assertEquals(Map.of("root", Map.of("item", Map.of("name", "Anna", "age", "30"))), new DomXmlParser().parse(xml));
    }

    @Test
    void xmlToCsv() throws IOException {
        String csv = convert(file("people.xml", PEOPLE_XML), "out.csv");

        assertEquals("name,age\nAnna,30\nOla,25\n", csv);
    }

    @Test
    void csvWithoutHeaderUsesTheColumnMapping() throws IOException {
        Path input = file("no-header.csv", "1,Anna\n2,Ola\n");
        Path output = tempDir.resolve("out.json");

        facade.convert(input, output, new ConversionOptions(List.of("id", "name")));

        assertEquals(List.of(Map.of("id", "1", "name", "Anna"), Map.of("id", "2", "name", "Ola")),
                new JacksonJsonParser().parse(Files.readString(output)));
    }

    @Test
    void jsonSurvivesAJourneyThroughXmlAndBack() throws IOException {
        Path json = file("data.json", "{\"person\": {\"name\": \"Anna\", \"city\": \"Kyiv\"}}");
        Path xml = tempDir.resolve("data.xml");
        Path back = tempDir.resolve("back.json");

        facade.convert(json, xml, ConversionOptions.defaults());
        facade.convert(xml, back, ConversionOptions.defaults());

        assertEquals(new JacksonJsonParser().parse(Files.readString(json)),
                new JacksonJsonParser().parse(Files.readString(back)));
    }

    @Test
    void invalidJsonGivesAFriendlyErrorAndNoOutputFile() throws IOException {
        Path input = file("broken.json", "{\"name\": }");
        Path output = tempDir.resolve("out.xml");

        ConversionException error = assertThrows(ConversionException.class,
                () -> facade.convert(input, output, ConversionOptions.defaults()));

        assertTrue(error.getMessage().contains("not valid"));
        assertTrue(Files.notExists(output));
    }

    @Test
    void generatorOutputCanBeReadBack() {
        // a quick check that the JSON generator and parser agree with each other
        Object data = Map.of("a", List.of(1, 2, 3));

        assertEquals(data, new JacksonJsonParser().parse(new JacksonJsonGenerator().generate(data)));
    }
}
