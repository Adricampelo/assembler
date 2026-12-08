
package parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Parser {

    private final List<String> instructions;
    private int currentIndex = -1;
    private String currentInstruction;

    public Parser(String fileName) throws IOException {
        this.instructions = new ArrayList<>();

        List<String> lines = Files.readAllLines(Path.of(fileName));

        for (String line : lines) {

            String cleanLine = line.split("//", 2)[0];


            cleanLine = cleanLine.replaceAll("\\s+", "");


            if (!cleanLine.isEmpty()) {
                instructions.add(cleanLine);
            }
        }
    }

    public List<String> getInstructions() {
        return List.copyOf(instructions);
    }

    public boolean hasMoreInstructions() {
        return currentIndex + 1 < instructions.size();
    }

    public void advance() {
        if (!hasMoreInstructions()) {
            throw new IllegalStateException("Não existem mais instruções.");
        }

        currentIndex++;
        currentInstruction = instructions.get(currentIndex);
    }

    public String instructionType() {
        if (currentInstruction == null) {
            throw new IllegalStateException("Nenhuma instrução foi selecionada.");
        }

        if (currentInstruction.startsWith("@")) {
            return "A_INSTRUCTION";
        }

        if (currentInstruction.startsWith("(")) {
            return "L_INSTRUCTION";
        }

        return "C_INSTRUCTION";
    }

    public String symbol() {
        if (currentInstruction.startsWith("@")) {
            return currentInstruction.substring(1);
        }

        if (currentInstruction.startsWith("(") && currentInstruction.endsWith(")")) {
            return currentInstruction.substring(1, currentInstruction.length() - 1);
        }

        throw new IllegalStateException("A instrução atual não possui símbolo.");
    }

    public String dest() {
        if (!currentInstruction.contains("=")) {
            return "";
        }

        return currentInstruction.split("=")[0];
    }

    public String comp() {
        String instruction = currentInstruction;

        if (instruction.contains("=")) {
            instruction = instruction.split("=")[1];
        }

        if (instruction.contains(";")) {
            instruction = instruction.split(";")[0];
        }

        return instruction;
    }

    public String jump() {
        if (!currentInstruction.contains(";")) {
            return "";
        }

        return currentInstruction.split(";")[1];
    }
}
