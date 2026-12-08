
import parser.Parser;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) throws IOException {

        if (args.length != 1) {
            System.out.println("Uso: java Main <arquivo.asm>");
            return;
        }

        Path inputPath = Path.of(args[0]);

        if (!Files.exists(inputPath)) {
            System.out.println("Arquivo não encontrado: " + inputPath);
            return;
        }

        String inputName = inputPath.getFileName().toString();
        int extensionIndex = inputName.lastIndexOf('.');

        String outputName = extensionIndex > 0
                ? inputName.substring(0, extensionIndex) + ".hack"
                : inputName + ".hack";

        Path outputPath = inputPath.resolveSibling(outputName);

        Parser parser = new Parser(inputPath.toString());

        try (BufferedWriter writer = Files.newBufferedWriter(outputPath)) {

            while (parser.hasMoreInstructions()) {

                parser.advance();

                String machineCode = "";

                switch (parser.instructionType()) {

                    case "A_INSTRUCTION":
                        machineCode = Assembler.translateAInstruction(
                                parser.symbol()
                        );
                        break;

                    case "C_INSTRUCTION":
                        machineCode = Assembler.translateCInstruction(
                                parser.dest(),
                                parser.comp(),
                                parser.jump()
                        );
                        break;

                    case "L_INSTRUCTION":
                        // Declarações de rótulos não geram código binário.
                        continue;

                    default:
                        throw new IllegalArgumentException(
                                "Tipo de instrução desconhecido."
                        );
                }

                writer.write(machineCode);
                writer.newLine();
            }
        }

        System.out.println("Arquivo gerado com sucesso: " + outputPath);
    }
}
