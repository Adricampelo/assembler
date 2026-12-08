
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AssemblerTest {

    @Test
    void deveTraduzirAInstruction() {
        assertEquals(
                "0000000000000000",
                Assembler.translateAInstruction("0")
        );

        assertEquals(
                "0000000000000001",
                Assembler.translateAInstruction("1")
        );

        assertEquals(
                "0000000000010101",
                Assembler.translateAInstruction("21")
        );

        assertEquals(
                "0000000001100100",
                Assembler.translateAInstruction("100")
        );

        assertEquals(
                "0111111111111111",
                Assembler.translateAInstruction("32767")
        );
    }

    @Test
    void deveRejeitarValoresForaDoIntervalo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Assembler.translateAInstruction("-1")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> Assembler.translateAInstruction("32768")
        );
    }

    @Test
    void deveRejeitarValoresNaoNumericos() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Assembler.translateAInstruction("LOOP")
        );
    }


    @Test
    void deveTraduzirCInstructionComDestino() {
        assertEquals(
                "1110110000010000",
                Assembler.translateCInstruction("D", "A", "")
        );

        assertEquals(
                "1111110000010000",
                Assembler.translateCInstruction("D", "M", "")
        );

        assertEquals(
                "1110001100001000",
                Assembler.translateCInstruction("M", "D", "")
        );
    }

    @Test
    void deveTraduzirCInstructionComSalto() {
        assertEquals(
                "1110101010000111",
                Assembler.translateCInstruction("", "0", "JMP")
        );

        assertEquals(
                "1110001100000001",
                Assembler.translateCInstruction("", "D", "JGT")
        );
    }

    @Test
    void deveTraduzirCInstructionComDestinoEsalto() {
        assertEquals(
                "1110001100010001",
                Assembler.translateCInstruction("D", "D", "JGT")
        );
    }


}
