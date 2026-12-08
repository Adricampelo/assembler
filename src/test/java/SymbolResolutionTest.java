import org.junit.jupiter.api.Test;
import symboltable.SymbolTable;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SymbolResolutionTest {

    @Test
    void deveManterNumerosComoNumeros() {
        assertEquals(
                "0000000000010101",
                Assembler.translateAInstruction("21", new SymbolTable())
        );
    }

    @Test
    void deveResolverSimbolosPredefinidos() {
        SymbolTable st = new SymbolTable();

        assertEquals("0000000000000000", Assembler.translateAInstruction("R0", st));
        assertEquals("0000000000001111", Assembler.translateAInstruction("R15", st));
        assertEquals("0100000000000000", Assembler.translateAInstruction("SCREEN", st));
        assertEquals("0110000000000000", Assembler.translateAInstruction("KBD", st));
    }

    @Test
    void deveResolverRotulos() {
        SymbolTable st = new SymbolTable();
        st.addEntry("LOOP", 10);

        assertEquals("0000000000001010", Assembler.translateAInstruction("LOOP", st));
    }

    @Test
    void deveAlocarVariaveisAPartirDe16SemRepetirEndereco() {
        SymbolTable st = new SymbolTable();

        assertEquals("0000000000010000", Assembler.translateAInstruction("i", st));
        assertEquals("0000000000010001", Assembler.translateAInstruction("sum", st));
        // reutilizar a variável não consome novo endereço
        assertEquals("0000000000010000", Assembler.translateAInstruction("i", st));
        assertEquals("0000000000010010", Assembler.translateAInstruction("outra", st));
    }
}