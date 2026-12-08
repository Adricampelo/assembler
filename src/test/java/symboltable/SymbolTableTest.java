package symboltable;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SymbolTableTest {

    @Test
    void deveConterSimbolosPredefinidos() {
        SymbolTable st = new SymbolTable();

        assertEquals(0, st.getAddress("R0"));
        assertEquals(15, st.getAddress("R15"));
        assertEquals(0, st.getAddress("SP"));
        assertEquals(1, st.getAddress("LCL"));
        assertEquals(2, st.getAddress("ARG"));
        assertEquals(3, st.getAddress("THIS"));
        assertEquals(4, st.getAddress("THAT"));
        assertEquals(16384, st.getAddress("SCREEN"));
        assertEquals(24576, st.getAddress("KBD"));
    }

    @Test
    void deveAdicionarEConsultarEntradas() {
        SymbolTable st = new SymbolTable();

        assertFalse(st.contains("LOOP"));
        st.addEntry("LOOP", 10);

        assertTrue(st.contains("LOOP"));
        assertEquals(10, st.getAddress("LOOP"));
    }

    @Test
    void deveRejeitarSimboloInexistente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SymbolTable().getAddress("NAO_EXISTE")
        );
    }

    @Test
    void deveAlocarVariaveisAPartirDe16() {
        SymbolTable st = new SymbolTable();

        assertEquals(16, st.addVariable("i"));
        assertEquals(17, st.addVariable("sum"));
        assertEquals(16, st.getAddress("i"));
        assertEquals(17, st.getAddress("sum"));
    }
}