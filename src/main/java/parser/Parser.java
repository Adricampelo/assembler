
package parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Parser {

    private final List<String> instructions;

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
}
