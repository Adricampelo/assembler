import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import parser.Parser;
import symboltable.SymbolTable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class FirstPassTest {

    @TempDir
    Path tempDir;

    @Test
    void deveRegistrarRotulosComEnderecoDaProximaInstrucao() throws IOException {
        Path file = tempDir.resolve("Rotulos.asm");

        Files.writeString(file, """
                @2          // 0
                D=A         // 1
                (LOOP)      // nao conta: aponta para 2
                @3          // 2
                D=D+A       // 3
                (END)       // aponta para 4
                @END        // 4
                0;JMP       // 5
                """);

        SymbolTable st = new SymbolTable();
        Assembler.firstPass(new Parser(file.toString()), st);

        assertEquals(2, st.getAddress("LOOP"));
        assertEquals(4, st.getAddress("END"));
    }

    @Test
    void naoDeveRegistrarVariaveisNemGerarCodigo() throws IOException {
        Path file = tempDir.resolve("Variavel.asm");
        Files.writeString(file, "@i\nM=1\n");

        SymbolTable st = new SymbolTable();
        Assembler.firstPass(new Parser(file.toString()), st);

        assertFalse(st.contains("i"));
    }
}