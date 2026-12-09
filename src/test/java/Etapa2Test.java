import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Etapa2Test {

    @TempDir
    Path tempDir;

    private static final List<String> MAX_ESPERADO = List.of(
            "0000000000000000",
            "1111110000010000",
            "0000000000000001",
            "1111010011010000",
            "0000000000001010",
            "1110001100000001",
            "0000000000000001",
            "1111110000010000",
            "0000000000001100",
            "1110101010000111",
            "0000000000000000",
            "1111110000010000",
            "0000000000000010",
            "1110001100001000",
            "0000000000001110",
            "1110101010000111"
    );

    private static final List<String> RECT_ESPERADO = List.of(
            "0000000000000000",
            "1111110000010000",
            "0000000000010111",
            "1110001100000110",
            "0000000000010000",
            "1110001100001000",
            "0100000000000000",
            "1110110000010000",
            "0000000000010001",
            "1110001100001000",
            "0000000000010001",
            "1111110000100000",
            "1110111010001000",
            "0000000000010001",
            "1111110000010000",
            "0000000000100000",
            "1110000010010000",
            "0000000000010001",
            "1110001100001000",
            "0000000000010000",
            "1111110010011000",
            "0000000000001010",
            "1110001100000001",
            "0000000000010111",
            "1110101010000111"
    );

    private List<String> montar(String nome) throws IOException {
        Path asm = tempDir.resolve(nome + ".asm");

        try (InputStream in = getClass().getResourceAsStream("/programs/" + nome + ".asm")) {
            Files.copy(in, asm, StandardCopyOption.REPLACE_EXISTING);
        }

        Main.main(new String[]{asm.toString()});

        return Files.readAllLines(tempDir.resolve(nome + ".hack"));
    }

    @Test
    void maxLDeveGerarOBinarioEsperado() throws IOException {
        assertEquals(MAX_ESPERADO, montar("MaxL"));
    }

    @Test
    void rectLDeveGerarOBinarioEsperado() throws IOException {
        assertEquals(RECT_ESPERADO, montar("RectL"));
    }

    @Test
    void maxDeveResolverRotulosUsadosAntesDaDeclaracao() throws IOException {
        List<String> hack = montar("Max");

        assertEquals(MAX_ESPERADO, hack);
        assertEquals(montar("MaxL"), hack);
    }

    @Test
    void rectDeveResolverRotulosVariaveisEPredefinidos() throws IOException {
        List<String> hack = montar("Rect");

        assertEquals(RECT_ESPERADO, hack);
        assertEquals(montar("RectL"), hack);
    }

    @Test
    void todaLinhaDeveTerExatamente16Bits() throws IOException {
        for (String linha : montar("Rect")) {
            assertTrue(linha.matches("[01]{16}"));
        }
    }
}
