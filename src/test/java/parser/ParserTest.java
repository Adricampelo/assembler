
package parser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParserTest {

    @TempDir
    Path tempDir;

    @Test
    void deveLerEFiltrarInstrucoes() throws IOException {
        Path file = tempDir.resolve("Add.asm");

        Files.writeString(file, """
                // Programa de soma

                @2
                D=A

                @3
                D=D+A

                @0
                M=D // Armazena resultado
                """);

        Parser parser = new Parser(file.toString());

        List<String> expected = List.of(
                "@2",
                "D=A",
                "@3",
                "D=D+A",
                "@0",
                "M=D"
        );

        assertEquals(expected, parser.getInstructions());
    }
}
