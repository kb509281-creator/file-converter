package com.example.converter.convert;

import com.example.converter.generator.Generator;
import com.example.converter.generator.GeneratorFactory;
import com.example.converter.parser.Parser;
import com.example.converter.parser.ParserFactory;
import com.example.converter.utils.ConversionException;
import com.example.converter.utils.ConversionOptions;
import com.example.converter.utils.FileFormat;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConversionStrategyFactoryTest {

    private final ParserFactory parserFactory = mock(ParserFactory.class);
    private final GeneratorFactory generatorFactory = mock(GeneratorFactory.class);
    private final Parser parser = mock(Parser.class);
    private final Generator generator = mock(Generator.class);
    private final ConversionStrategyFactory factory = new ConversionStrategyFactory(parserFactory, generatorFactory);

    @Test
    void strategyUsesTheParserAndGeneratorOfTheFormats() {
        ConversionOptions options = ConversionOptions.defaults();
        when(parserFactory.create(FileFormat.CSV, options)).thenReturn(parser);
        when(generatorFactory.create(FileFormat.JSON)).thenReturn(generator);
        when(parser.parse("a,b")).thenReturn("tree");
        when(generator.generate("tree")).thenReturn("result");

        ConversionStrategy strategy = factory.create(FileFormat.CSV, FileFormat.JSON, options);

        assertEquals(FileFormat.CSV, strategy.sourceFormat());
        assertEquals(FileFormat.JSON, strategy.targetFormat());
        assertEquals("result", strategy.convert("a,b"));
        verify(parser).parse("a,b");
        verify(generator).generate("tree");
    }

    @Test
    void sameFormatIsRejected() {
        ConversionException error = assertThrows(ConversionException.class,
                () -> factory.create(FileFormat.XML, FileFormat.XML, ConversionOptions.defaults()));

        assertTrue(error.getMessage().contains("both"));
    }
}
