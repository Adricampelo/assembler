import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ProgramasOficiaisTest {

    private static final Path PASTA = Path.of("projects", "06");

    @TempDir
    Path tempDir;

    private Path localizar(String nomeDoArquivo) throws IOException {
        assumeTrue(Files.isDirectory(PASTA),
                "Pasta projects/06 não encontrada: teste ignorado");

        try (Stream<Path> arquivos = Files.walk(PASTA)) {
            Optional<Path> achado = arquivos
                    .filter(p -> p.getFileName().toString().equals(nomeDoArquivo))
                    .findFirst();

            assumeTrue(achado.isPresent(),
                    "Arquivo não encontrado em projects/06: " + nomeDoArquivo);

            return achado.get();
        }
    }

    private List<String> montar(String nome) throws IOException {
        Path copia = tempDir.resolve(nome + ".asm");
        Files.copy(localizar(nome + ".asm"), copia, StandardCopyOption.REPLACE_EXISTING);

        Main.main(new String[]{copia.toString()});

        return Files.readAllLines(tempDir.resolve(nome + ".hack"));
    }

    private void verificarFormato(List<String> hack) {
        assertTrue(!hack.isEmpty(), "O .hack não pode ser vazio");

        for (int i = 0; i < hack.size(); i++) {
            assertTrue(hack.get(i).matches("[01]{16}"),
                    "Linha " + (i + 1) + " inválida: " + hack.get(i));
        }
    }


    private void compararComVersaoL(String comSimbolos, String semSimbolos) throws IOException {
        List<String> a = montar(comSimbolos);
        List<String> b = montar(semSimbolos);

        verificarFormato(a);
        assertEquals(b.size(), a.size(), "Quantidade de instruções diferente");
        assertEquals(b, a, comSimbolos + ".hack difere de " + semSimbolos + ".hack");
    }

    private void compararComReferencia(String nome) throws IOException {
        List<String> referencia = Files.readAllLines(localizar(nome + "_referencia.hack"));
        assertEquals(referencia, montar(nome), nome + ".hack difere da referência oficial");
    }

    // ---------- Etapa 1 ----------

    @Test
    void add() throws IOException {
        List<String> hack = montar("Add");

        assertEquals(List.of(
                "0000000000000010",
                "1110110000010000",
                "0000000000000011",
                "1110000010010000",
                "0000000000000000",
                "1110001100001000"
        ), hack);
    }

    @Test
    void maxIgualAMaxL() throws IOException {
        compararComVersaoL("Max", "MaxL");
    }

    @Test
    void rectIgualARectL() throws IOException {
        compararComVersaoL("Rect", "RectL");
    }

    @Test
    void pongIgualAPongL() throws IOException {
        compararComVersaoL("Pong", "PongL");
    }


    @Test
    void maxIgualAReferenciaOficial() throws IOException {
        compararComReferencia("Max");
    }

    @Test
    void rectIgualAReferenciaOficial() throws IOException {
        compararComReferencia("Rect");
    }

    @Test
    void pongIgualAReferenciaOficial() throws IOException {
        compararComReferencia("Pong");
    }
}