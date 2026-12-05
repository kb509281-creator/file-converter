package com.example.converter.generator;

import com.example.converter.utils.FileFormat;

/** Factory Method: creates the generator for a file format. */
public interface GeneratorFactory {

    Generator create(FileFormat format);
}
