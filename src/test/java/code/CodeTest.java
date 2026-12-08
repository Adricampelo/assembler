
package code;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CodeTest {

    @Test
    void deveTraduzirDestinos() {
        assertEquals("000", Code.dest(""));
        assertEquals("001", Code.dest("M"));
        assertEquals("010", Code.dest("D"));
        assertEquals("011", Code.dest("MD"));
        assertEquals("011", Code.dest("DM"));
        assertEquals("111", Code.dest("AMD"));
        assertEquals("111", Code.dest("ADM"));
    }

    @Test
    void deveTraduzirComputacoes() {
        assertEquals("0101010", Code.comp("0"));
        assertEquals("0001100", Code.comp("D"));
        assertEquals("0011111", Code.comp("D+1"));
        assertEquals("1000010", Code.comp("D+M"));
        assertEquals("1010101", Code.comp("D|M"));
    }

    @Test
    void deveTraduzirSaltos() {
        assertEquals("000", Code.jump(""));
        assertEquals("001", Code.jump("JGT"));
        assertEquals("010", Code.jump("JEQ"));
        assertEquals("111", Code.jump("JMP"));
    }
}
