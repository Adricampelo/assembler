
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @TempDir
    Path tempDir;

    @Test
    void deveLerArquivoAsmEGerarArquivoHack() throws IOException {

        Path input = tempDir.resolve("Add.asm");

        Files.writeString(input, """
                @2
                D=A
                @3
                D=D+A
                @0
                M=D
                """);

        Main.main(new String[]{input.toString()});

        Path output = tempDir.resolve("Add.hack");

        assertTrue(Files.exists(output));

        List<String> linhas = Files.readAllLines(output);

        assertEquals(
                List.of(
                        "0000000000000010",
                        "1110110000010000",
                        "0000000000000011",
                        "1110000010010000",
                        "0000000000000000",
                        "1110001100001000"
                ),
                linhas
        );
    }
}
