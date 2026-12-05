package com.example.converter.convert;

import com.example.converter.utils.ConversionException;
import com.example.converter.utils.ConversionOptions;
import com.example.converter.utils.FileFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ConverterFacadeTest {

    @TempDir
    Path tempDir;

    private final ConversionStrategyFactory strategyFactory = mock(ConversionStrategyFactory.class);
    private final ConversionStrategy strategy = mock(ConversionStrategy.class);
    private final ConverterFacade facade = new ConverterFacade(strategyFactory);

    @Test
    void readsTheInputConvertsAndWritesTheOutput() throws IOException {
        Path input = tempDir.resolve("in.json");
        Path output = tempDir.resolve("out.xml");
        Files.writeString(input, "{\"a\":1}");
        when(strategyFactory.create(FileFormat.JSON, FileFormat.XML, ConversionOptions.defaults()))
                .thenReturn(strategy);
        when(strategy.convert("{\"a\":1}")).thenReturn("<a>1</a>");

        facade.convert(input, output, ConversionOptions.defaults());

        assertEquals("<a>1</a>", Files.readString(output));
        verify(strategy).convert("{\"a\":1}");
    }

    @Test
    void unknownInputExtensionIsRejected() {
        ConversionException error = assertThrows(ConversionException.class,
                () -> facade.convert(tempDir.resolve("in.txt"), tempDir.resolve("out.xml"), ConversionOptions.defaults()));

        assertTrue(error.getMessage().contains("Supported extensions"));
        verifyNoInteractions(strategyFactory);
    }

    @Test
    void sameFormatIsRejected() {
        ConversionException error = assertThrows(ConversionException.class,
                () -> facade.convert(tempDir.resolve("in.json"), tempDir.resolve("out.json"), ConversionOptions.defaults()));

        assertTrue(error.getMessage().contains("both"));
        verifyNoInteractions(strategyFactory);
    }

    @Test
    void csvMappingIsOnlyAllowedForCsvInput() {
        ConversionOptions options = new ConversionOptions(List.of("id", "name"));

        ConversionException error = assertThrows(ConversionException.class,
                () -> facade.convert(tempDir.resolve("in.json"), tempDir.resolve("out.xml"), options));

        assertTrue(error.getMessage().contains("--csv-mapping"));
    }

    @Test
    void missingInputFileIsReported() {
        ConversionException error = assertThrows(ConversionException.class,
                () -> facade.convert(tempDir.resolve("missing.json"), tempDir.resolve("out.xml"), ConversionOptions.defaults()));

        assertTrue(error.getMessage().contains("was not found"));
        verifyNoInteractions(strategyFactory);
    }

    @Test
    void outputIsNotCreatedWhenTheConversionFails() throws IOException {
        Path input = tempDir.resolve("in.json");
        Path output = tempDir.resolve("out.xml");
        Files.writeString(input, "broken");
        when(strategyFactory.create(FileFormat.JSON, FileFormat.XML, ConversionOptions.defaults()))
                .thenReturn(strategy);
        when(strategy.convert("broken")).thenThrow(new ConversionException("The JSON file is not valid."));

        assertThrows(ConversionException.class, () -> facade.convert(input, output, ConversionOptions.defaults()));

        assertFalse(Files.exists(output));
    }
}
