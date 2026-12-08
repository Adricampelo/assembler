import code.Code;
import parser.Parser;
import symboltable.SymbolTable;

public class Assembler {

    public static String translateAInstruction(String symbol) {
        int value;

        try {
            value = Integer.parseInt(symbol);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "A-instruction deve possuir um valor numérico nesta etapa: " + symbol
            );
        }

        if (value < 0 || value > 32767) {
            throw new IllegalArgumentException(
                    "Valor da A-instruction fora do intervalo permitido: " + value
            );
        }

        String binary = Integer.toBinaryString(value);

        return String.format("%16s", binary).replace(' ', '0');
    }

    public static String translateCInstruction(
            String dest,
            String comp,
            String jump
    ) {
        return "111"
                + Code.comp(comp)
                + Code.dest(dest)
                + Code.jump(jump);
    }


    public static void firstPass(Parser parser, SymbolTable symbolTable) {
        int rom = 0;

        while (parser.hasMoreInstructions()) {
            parser.advance();

            if (parser.instructionType().equals("L_INSTRUCTION")) {
                symbolTable.addEntry(parser.symbol(), rom);
            } else {
                rom++;
            }
        }
    }


    public static String translateAInstruction(String symbol, SymbolTable symbolTable) {
        if (symbol.matches("\\d+")) {
            return translateAInstruction(symbol);
        }

        int address;

        if (symbolTable.contains(symbol)) {
            address = symbolTable.getAddress(symbol);
        } else {
            address = symbolTable.addVariable(symbol);
        }

        return translateAInstruction(String.valueOf(address));
    }

}