import code.Code;
import parser.Parser;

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


}
