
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

    @Test
    void deveIdentificarTiposDeInstrucoes() throws IOException {
        Path file = tempDir.resolve("Tipos.asm");

        Files.writeString(file, """
            @21
            D=A
            (LOOP)
            """);

        Parser parser = new Parser(file.toString());

        assertEquals(true, parser.hasMoreInstructions());

        parser.advance();
        assertEquals("A_INSTRUCTION", parser.instructionType());

        parser.advance();
        assertEquals("C_INSTRUCTION", parser.instructionType());

        parser.advance();
        assertEquals("L_INSTRUCTION", parser.instructionType());

        assertEquals(false, parser.hasMoreInstructions());
    }

    @Test
    void deveDecomporInstrucoes() throws IOException {
        Path file = tempDir.resolve("Decomposicao.asm");

        Files.writeString(file, """
            @21
            (LOOP)
            D=M+1;JGT
            M=D
            0;JMP
            """);

        Parser parser = new Parser(file.toString());

        // A-instruction
        parser.advance();
        assertEquals("A_INSTRUCTION", parser.instructionType());
        assertEquals("21", parser.symbol());

        // L-instruction
        parser.advance();
        assertEquals("L_INSTRUCTION", parser.instructionType());
        assertEquals("LOOP", parser.symbol());

        // C-instruction com dest, comp e jump
        parser.advance();
        assertEquals("C_INSTRUCTION", parser.instructionType());
        assertEquals("D", parser.dest());
        assertEquals("M+1", parser.comp());
        assertEquals("JGT", parser.jump());

        // C-instruction sem jump
        parser.advance();
        assertEquals("M", parser.dest());
        assertEquals("D", parser.comp());
        assertEquals("", parser.jump());

        // C-instruction sem dest
        parser.advance();
        assertEquals("", parser.dest());
        assertEquals("0", parser.comp());
        assertEquals("JMP", parser.jump());
    }
}
